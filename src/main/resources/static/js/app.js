// ==========================================================================
// AuraFit SPA Controller Application
// ==========================================================================

document.addEventListener('DOMContentLoaded', () => {
    // Application State
    const state = {
        user: null,
        profile: null,
        plan: null,
        currentView: 'auth',
        workoutType: 'home', // 'home' or 'gym'
        selectedWorkoutDay: 'Monday',
        weightChart: null,
        macroChart: null
    };

    // DOM Elements Cache
    const views = {
        auth: document.getElementById('auth-view'),
        assessment: document.getElementById('assessment-view'),
        app: document.getElementById('app-layout'),
        dashboard: document.getElementById('view-dashboard'),
        workout: document.getElementById('view-workout'),
        meal: document.getElementById('view-meal'),
        tracker: document.getElementById('view-tracker'),
        chat: document.getElementById('view-chat'),
        report: document.getElementById('view-report')
    };

    // Initialize application
    init();

    async function init() {
        setupNavigation();
        setupAuthForms();
        setupAssessmentForm();
        setupDashboardQuickAdds();
        setupWorkoutTabControls();
        setupProgressLogForm();
        setupChatbotControls();
        setupGoogleSignIn();
        
        // Check url parameters for forgot-password reset token
        const urlParams = new URLSearchParams(window.location.search);
        const resetToken = urlParams.get('resetToken');
        if (resetToken) {
            showAuthForm('reset-pass');
            document.getElementById('reset-token').value = resetToken;
            switchView('auth');
            return;
        }

        // Check active session
        try {
            const user = await api.getCurrentUser();
            if (!user.authenticated) {
                switchView('auth');
                showAuthForm('login');
                return;
            }

            state.user = user;
            
            // Try fetching profile
            try {
                const profile = await api.getProfile();
                state.profile = profile;
                // Go to dashboard
                switchView('app');
                navigateToTab('dashboard');
            } catch (err) {
                // Profile not filled, redirect to assessment
                switchView('assessment');
            }
        } catch (err) {
            // Not authenticated, show login
            switchView('auth');
            showAuthForm('login');
        }
    }

    // ==========================================================================
    // View Switchers & Navigation
    // ==========================================================================
    function switchView(viewName) {
        Object.keys(views).forEach(key => {
            if (key === viewName) {
                views[key].classList.add('active');
            } else {
                views[key].classList.remove('active');
            }
        });
        state.currentView = viewName;
    }

    function setupNavigation() {
        // Sidebar navigation items
        document.querySelectorAll('.nav-item').forEach(item => {
            item.addEventListener('click', (e) => {
                e.preventDefault();
                const tabName = item.getAttribute('data-view');
                navigateToTab(tabName);
            });
        });

        // Dashboard quick links
        document.querySelector('.link-view-workout').addEventListener('click', () => navigateToTab('workout'));
        document.querySelector('.link-view-diet').addEventListener('click', () => navigateToTab('meal'));

        // Logout
        document.getElementById('btn-logout').addEventListener('click', async () => {
            try {
                await api.logout();
                state.user = null;
                state.profile = null;
                state.plan = null;
                switchView('auth');
                showAuthForm('login');
            } catch (err) {
                alert('Failed to log out: ' + err.message);
            }
        });
    }

    async function navigateToTab(tabName) {
        // Toggle active states in sidebar
        document.querySelectorAll('.nav-item').forEach(item => {
            if (item.getAttribute('data-view') === tabName) {
                item.classList.add('active');
            } else {
                item.classList.remove('active');
            }
        });

        // Hide all views inside app layout
        document.querySelectorAll('.content-view').forEach(view => {
            view.classList.remove('active');
        });

        // Show targets
        const targetView = document.getElementById(`view-${tabName}`);
        if (targetView) targetView.classList.add('active');

        // Load tab-specific data
        if (tabName === 'dashboard') {
            await loadDashboardData();
        } else if (tabName === 'workout') {
            await loadWorkoutData();
        } else if (tabName === 'meal') {
            await loadMealData();
        } else if (tabName === 'tracker') {
            await loadTrackerData();
        } else if (tabName === 'chat') {
            await loadChatHistory();
        } else if (tabName === 'report') {
            await loadReportData();
        }
    }

    // ==========================================================================
    // Auth Forms Actions
    // ==========================================================================
    function showAuthForm(formName) {
        const containers = {
            login: document.getElementById('login-container'),
            register: document.getElementById('register-container'),
            forgot: document.getElementById('forgot-pass-container'),
            reset: document.getElementById('reset-pass-container')
        };
        Object.keys(containers).forEach(key => {
            if (key === formName) {
                containers[key].classList.add('active');
            } else {
                containers[key].classList.remove('active');
            }
        });
        document.getElementById('auth-message').className = 'message-banner';
    }

    function setupAuthForms() {
        // Nav Links toggling between login and register
        document.getElementById('link-show-register').addEventListener('click', (e) => { e.preventDefault(); showAuthForm('register'); });
        document.getElementById('link-show-login').addEventListener('click', (e) => { e.preventDefault(); showAuthForm('login'); });
        document.getElementById('link-forgot-pass').addEventListener('click', (e) => { e.preventDefault(); showAuthForm('forgot'); });
        document.getElementById('link-back-login').addEventListener('click', (e) => { e.preventDefault(); showAuthForm('login'); });

        const messageBanner = document.getElementById('auth-message');

        const showMessage = (text, isSuccess) => {
            messageBanner.innerText = text;
            messageBanner.className = `message-banner ${isSuccess ? 'success' : 'error'}`;
        };

        // Form Submissions
        document.getElementById('login-form').addEventListener('submit', async (e) => {
            e.preventDefault();
            const username = document.getElementById('login-username').value;
            const pass = document.getElementById('login-password').value;
            try {
                const user = await api.login(username, pass);
                state.user = user;
                showMessage('Login successful! Loading dashboard...', true);
                
                // Fetch profile to choose routing
                setTimeout(async () => {
                    try {
                        const profile = await api.getProfile();
                        state.profile = profile;
                        switchView('app');
                        navigateToTab('dashboard');
                    } catch (err) {
                        switchView('assessment');
                    }
                }, 800);
            } catch (err) {
                showMessage(err.message, false);
            }
        });

        document.getElementById('register-form').addEventListener('submit', async (e) => {
            e.preventDefault();
            const username = document.getElementById('reg-username').value;
            const email = document.getElementById('reg-email').value;
            const pass = document.getElementById('reg-password').value;
            try {
                await api.register(username, email, pass);
                showMessage('Registration successful! Please log in below.', true);
                setTimeout(() => {
                    showAuthForm('login');
                    document.getElementById('login-username').value = username;
                }, 1500);
            } catch (err) {
                showMessage(err.message, false);
            }
        });

        document.getElementById('forgot-pass-form').addEventListener('submit', async (e) => {
            e.preventDefault();
            const email = document.getElementById('forgot-email').value;
            try {
                await api.forgotPassword(email);
                showMessage('If email exists, a password reset link has been dispatched.', true);
            } catch (err) {
                showMessage(err.message, false);
            }
        });

        document.getElementById('reset-pass-form').addEventListener('submit', async (e) => {
            e.preventDefault();
            const token = document.getElementById('reset-token').value;
            const pass = document.getElementById('reset-password').value;
            try {
                await api.resetPassword(token, pass);
                showMessage('Password updated. Redirecting to login...', true);
                setTimeout(() => {
                    // Clean URL params
                    window.history.replaceState({}, document.title, window.location.pathname);
                    showAuthForm('login');
                }, 2000);
            } catch (err) {
                showMessage(err.message, false);
            }
        });
    }

    async function setupGoogleSignIn() {
        const loginSlot = document.getElementById('custom-google-login');
        const registerSlot = document.getElementById('custom-google-register');
        const loginNative = document.getElementById('google-login-native');
        const registerNative = document.getElementById('google-register-native');
        const messageBanner = document.getElementById('auth-message');

        const hideGoogleSignIn = () => {
            [loginSlot, registerSlot].forEach(slot => {
                slot.style.display = 'none';
                const divider = slot.previousElementSibling;
                if (divider && divider.classList.contains('auth-divider')) {
                    divider.style.display = 'none';
                }
            });
        };

        const showGoogleSetupMessage = (message) => {
            loginSlot.querySelector('.google-signin-face span').innerText = message;
            registerSlot.querySelector('.google-signin-face span').innerText = message;
        };

        showGoogleSetupMessage('Loading Google Sign-In...');

        let clientId;
        try {
            const config = await api.getGoogleClientId();
            if (!config.configured || !config.clientId) {
                hideGoogleSignIn();
                return;
            }
            clientId = config.clientId;
        } catch (err) {
            hideGoogleSignIn();
            return;
        }

        try {
            await loadGoogleIdentityScript();
        } catch (err) {
            messageBanner.innerText = 'Google Sign-In could not be loaded. Please use username and password login.';
            messageBanner.className = 'message-banner error';
            showGoogleSetupMessage('Google Sign-In unavailable');
            return;
        }

        const initGoogleClient = () => {
            if (window.google && window.google.accounts && window.google.accounts.id) {
                google.accounts.id.initialize({
                    client_id: clientId,
                    callback: async (response) => {
                        if (response.credential) {
                            try {
                                const user = await api.googleLogin(response.credential);
                                state.user = user;
                                messageBanner.innerText = 'Google Sign-In successful! Loading dashboard...';
                                messageBanner.className = 'message-banner success';
                                
                                setTimeout(async () => {
                                    try {
                                        const profile = await api.getProfile();
                                        state.profile = profile;
                                        switchView('app');
                                        navigateToTab('dashboard');
                                    } catch (err) {
                                        switchView('assessment');
                                    }
                                }, 800);
                            } catch (err) {
                                messageBanner.innerText = 'Google Sign-In failed: ' + err.message;
                                messageBanner.className = 'message-banner error';
                            }
                        }
                    }
                });

                const buttonOptions = {
                    theme: 'outline',
                    size: 'large',
                    type: 'standard',
                    shape: 'rectangular',
                    text: 'signin_with',
                    width: 420
                };
                google.accounts.id.renderButton(loginNative, buttonOptions);
                google.accounts.id.renderButton(registerNative, { ...buttonOptions, text: 'signup_with' });
                loginSlot.querySelector('.google-signin-face span').innerText = 'Sign in with Google';
                registerSlot.querySelector('.google-signin-face span').innerText = 'Sign up with Google';
            } else {
                setTimeout(initGoogleClient, 100);
            }
        };
        
        initGoogleClient();
    }

    function loadGoogleIdentityScript() {
        return new Promise((resolve, reject) => {
            if (window.google && window.google.accounts && window.google.accounts.id) {
                resolve();
                return;
            }

            const existingScript = document.querySelector('script[data-google-identity]');
            if (existingScript) {
                existingScript.addEventListener('load', resolve, { once: true });
                existingScript.addEventListener('error', reject, { once: true });
                return;
            }

            const script = document.createElement('script');
            script.src = 'https://accounts.google.com/gsi/client';
            script.async = true;
            script.defer = true;
            script.dataset.googleIdentity = 'true';
            script.onload = resolve;
            script.onerror = reject;
            document.head.appendChild(script);
        });
    }

    // ==========================================================================
    // Health Assessment & BMI Calculations
    // ==========================================================================
    function setupAssessmentForm() {
        const sections = document.querySelectorAll('.step-section');
        const steps = document.querySelectorAll('.step');
        const progressLine = document.querySelector('.step-bar');
        
        let currentStep = 1;

        // BMI Dynamic Calculator
        const heightInput = document.getElementById('as-height');
        const weightInput = document.getElementById('as-weight');
        const liveBmiVal = document.getElementById('live-bmi-val');
        const liveBmiStatus = document.getElementById('live-bmi-status');

        function updateBmiPreview() {
            const h = parseFloat(heightInput.value);
            const w = parseFloat(weightInput.value);
            if (h > 50 && w > 10) {
                const hMeters = h / 100;
                const bmi = w / (hMeters * hMeters);
                const rounded = Math.round(bmi * 10) / 10;
                liveBmiVal.innerText = rounded;

                if (rounded < 18.5) {
                    liveBmiStatus.innerText = 'Underweight';
                    liveBmiStatus.className = 'bmi-status text-warning';
                } else if (rounded >= 18.5 && rounded < 24.9) {
                    liveBmiStatus.innerText = 'Normal Range';
                    liveBmiStatus.className = 'bmi-status text-success';
                } else if (rounded >= 24.9 && rounded < 29.9) {
                    liveBmiStatus.innerText = 'Overweight';
                    liveBmiStatus.className = 'bmi-status text-warning';
                } else {
                    liveBmiStatus.innerText = 'Obesity Category';
                    liveBmiStatus.className = 'bmi-status text-error';
                }
            } else {
                liveBmiVal.innerText = '--';
                liveBmiStatus.innerText = 'Enter details above';
                liveBmiStatus.className = 'bmi-status';
            }
        }

        heightInput.addEventListener('input', updateBmiPreview);
        weightInput.addEventListener('input', updateBmiPreview);

        // Stepper Navigation
        document.querySelectorAll('.next-step').forEach(btn => {
            btn.addEventListener('click', () => {
                if (validateStep(currentStep)) {
                    currentStep++;
                    goToStep(currentStep);
                }
            });
        });

        document.querySelectorAll('.prev-step').forEach(btn => {
            btn.addEventListener('click', () => {
                currentStep--;
                goToStep(currentStep);
            });
        });

        function goToStep(stepNum) {
            sections.forEach(sec => {
                sec.classList.toggle('active', parseInt(sec.getAttribute('data-step')) === stepNum);
            });
            steps.forEach((step, idx) => {
                step.classList.toggle('active', idx + 1 === stepNum);
                step.classList.toggle('completed', idx + 1 < stepNum);
            });
            progressLine.style.width = `${((stepNum - 1) / (steps.length - 1)) * 100}%`;
        }

        function validateStep(stepNum) {
            // Very simple validity checks on input fields
            const activeSection = document.querySelector(`.step-section[data-step="${stepNum}"]`);
            const inputs = activeSection.querySelectorAll('input[required], select[required]');
            let isValid = true;
            inputs.forEach(input => {
                if (!input.checkValidity()) {
                    input.reportValidity();
                    isValid = false;
                }
            });
            return isValid;
        }

        // Stepper Submit action
        document.getElementById('assessment-form').addEventListener('submit', async (e) => {
            e.preventDefault();
            const submitBtn = document.getElementById('btn-assessment-submit');
            submitBtn.disabled = true;
            submitBtn.innerHTML = 'Analyzing... <i class="fa-solid fa-spinner fa-spin"></i>';

            const data = {
                fullName: document.getElementById('as-fullname').value,
                age: parseInt(document.getElementById('as-age').value),
                gender: document.getElementById('as-gender').value,
                height: parseFloat(document.getElementById('as-height').value),
                weight: parseFloat(document.getElementById('as-weight').value),
                fitnessGoal: document.getElementById('as-goal').value,
                activityLevel: document.getElementById('as-activity').value,
                workoutExperience: document.getElementById('as-experience').value,
                sleepHoursGoal: parseFloat(document.getElementById('as-sleep').value),
                foodPreference: document.getElementById('as-food').value,
                waterIntakeGoal: parseFloat(document.getElementById('as-water').value),
                medicalConditions: document.getElementById('as-medical').value
            };

            const assessmentBanner = document.getElementById('assessment-message');
            assessmentBanner.style.display = 'none';

            try {
                const profile = await api.saveProfile(data);
                state.profile = profile;
                
                // Show success
                assessmentBanner.innerText = 'Plans generated successfully! Welcome onboard.';
                assessmentBanner.className = 'message-banner success';
                assessmentBanner.style.display = 'block';

                setTimeout(() => {
                    // Navigate to application dashboard
                    switchView('app');
                    navigateToTab('dashboard');
                    
                    // Reset step indicators for future resets
                    currentStep = 1;
                    goToStep(1);
                    submitBtn.disabled = false;
                    submitBtn.innerHTML = 'Generate Plans <i class="fa-solid fa-wand-magic-sparkles"></i>';
                }, 1500);
            } catch (err) {
                assessmentBanner.innerText = 'AI analysis failed: ' + err.message;
                assessmentBanner.className = 'message-banner error';
                assessmentBanner.style.display = 'block';
                submitBtn.disabled = false;
                submitBtn.innerHTML = 'Generate Plans <i class="fa-solid fa-wand-magic-sparkles"></i>';
            }
        });
    }

    // ==========================================================================
    // Dashboard Rendering & Metrics logging
    // ==========================================================================
    async function loadDashboardData() {
        if (!state.profile) return;
        
        // Pop sidebar card details
        document.getElementById('user-display-name').innerText = state.profile.fullName;
        document.getElementById('user-display-goal').innerText = state.profile.fitnessGoal;

        // Fetch plan and today's log
        try {
            const plan = await api.getFitnessPlan();
            state.plan = plan;
        } catch (e) {
            console.warn('Plan could not be loaded directly.', e);
        }

        let todayLog = { waterIntake: 0, caloriesConsumed: 0, caloriesBurned: 0, workoutCompleted: false };
        try {
            todayLog = await api.getTodayLog();
        } catch (e) {
            console.warn('Today log empty.', e);
        }

        // Render demographic values
        document.getElementById('dash-weight').innerText = `${state.profile.weight} kg`;
        document.getElementById('dash-bmi').innerText = state.profile.bmi;
        document.getElementById('dash-sleep').innerText = state.profile.sleepHoursGoal;

        // Render Water log
        const waterTarget = state.profile.waterIntakeGoal;
        const waterLogged = todayLog.waterIntake || 0;
        document.getElementById('dash-water-target').innerText = waterTarget;
        document.getElementById('dash-water-target-total').innerText = waterTarget;
        document.getElementById('dash-water-logged').innerText = waterLogged;
        
        const waterPct = Math.min((waterLogged / waterTarget) * 100, 100);
        document.getElementById('bar-progress-water').style.width = `${waterPct}%`;

        // Render Calories
        const calorieTarget = state.plan ? state.plan.caloriesTarget : 2000;
        const calConsumed = todayLog.caloriesConsumed || 0;
        const calBurned = todayLog.caloriesBurned || 0;
        const netCalories = calConsumed - calBurned;

        document.getElementById('dash-calories-target').innerText = calorieTarget;
        document.getElementById('dash-cal-consumed').innerText = calConsumed;
        document.getElementById('dash-cal-burned').innerText = calBurned;
        document.getElementById('dash-cal-net').innerText = `${netCalories} / ${calorieTarget}`;

        const calPct = Math.min((calConsumed / calorieTarget) * 100, 100);
        document.getElementById('bar-progress-calories').style.width = `${calPct}%`;
        const barColor = netCalories > calorieTarget ? '#ff3333' : '#00f0ff';
        document.getElementById('bar-progress-calories').style.background = barColor;

        // Today's workout check off and preview
        const days = ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'];
        const currentDay = days[new Date().getDay()];
        
        let focusText = 'Rest Day / Recovery walk';
        if (state.plan && state.plan.workoutPlanJson) {
            try {
                const parsedWorkouts = JSON.parse(state.plan.workoutPlanJson);
                const todayWork = parsedWorkouts.workoutPlan.schedule.find(s => s.day === currentDay);
                if (todayWork) {
                    focusText = todayWork.focus || 'Rest Day';
                }
            } catch (e) {
                console.error('Failed parsing workout plan JSON', e);
            }
        }
        document.getElementById('dash-workout-focus').innerText = `${currentDay}: ${focusText}`;

        const chkWorkout = document.getElementById('chk-workout-complete');
        chkWorkout.checked = todayLog.workoutCompleted || false;

        // Today's meal plan preview
        if (state.plan && state.plan.dietPlanJson) {
            try {
                const parsedDiet = JSON.parse(state.plan.dietPlanJson);
                const diet = parsedDiet.dietPlan;
                document.getElementById('mini-meal-b').innerText = `${diet.breakfast.food} (${diet.breakfast.calories} kcal)`;
                document.getElementById('mini-meal-l').innerText = `${diet.lunch.food} (${diet.lunch.calories} kcal)`;
                document.getElementById('mini-meal-d').innerText = `${diet.dinner.food} (${diet.dinner.calories} kcal)`;
            } catch (e) {
                console.error('Diet parsing error', e);
            }
        }
    }

    function setupDashboardQuickAdds() {
        // Quick add water buttons
        document.querySelectorAll('.quick-water').forEach(btn => {
            btn.addEventListener('click', async () => {
                const amount = parseInt(btn.getAttribute('data-amount'));
                const loggedNow = parseInt(document.getElementById('dash-water-logged').innerText);
                
                try {
                    await api.saveLog({
                        waterIntake: loggedNow + amount,
                        logDate: new Date().toISOString().split('T')[0]
                    });
                    await loadDashboardData();
                } catch (e) {
                    alert('Logging failed: ' + e.message);
                }
            });
        });

        // Workout switch completion toggler
        document.getElementById('chk-workout-complete').addEventListener('change', async (e) => {
            const isCompleted = e.target.checked;
            try {
                await api.saveLog({
                    workoutCompleted: isCompleted,
                    logDate: new Date().toISOString().split('T')[0]
                });
                // Reload dashboard to keep synchronization
                await loadDashboardData();
            } catch (err) {
                alert('Logging failed: ' + err.message);
                e.target.checked = !isCompleted; // reset state
            }
        });
    }

    // ==========================================================================
    // Workout Schedule Controller
    // ==========================================================================
    function setupWorkoutTabControls() {
        // Day selection click
        document.querySelectorAll('.day-nav-btn').forEach(btn => {
            btn.addEventListener('click', () => {
                document.querySelectorAll('.day-nav-btn').forEach(b => b.classList.remove('active'));
                btn.classList.add('active');
                state.selectedWorkoutDay = btn.getAttribute('data-day');
                renderSelectedWorkout();
            });
        });

        // Home vs Gym toggle
        document.getElementById('btn-workout-home').addEventListener('click', () => {
            document.getElementById('btn-workout-home').classList.add('active');
            document.getElementById('btn-workout-gym').classList.remove('active');
            state.workoutType = 'home';
            renderSelectedWorkout();
        });

        document.getElementById('btn-workout-gym').addEventListener('click', () => {
            document.getElementById('btn-workout-gym').classList.add('active');
            document.getElementById('btn-workout-home').classList.remove('active');
            state.workoutType = 'gym';
            renderSelectedWorkout();
        });
    }

    async function loadWorkoutData() {
        if (!state.plan) {
            try {
                state.plan = await api.getFitnessPlan();
            } catch (e) {
                return;
            }
        }
        renderSelectedWorkout();
    }

    function renderSelectedWorkout() {
        if (!state.plan || !state.plan.workoutPlanJson) return;

        try {
            const parsed = JSON.parse(state.plan.workoutPlanJson);
            const workoutPlan = parsed.workoutPlan;

            // Warm up and cool down
            document.getElementById('workout-warmup-txt').innerText = workoutPlan.warmup || '5 mins stretch';
            document.getElementById('workout-cooldown-txt').innerText = workoutPlan.cooldown || '5 mins recovery stretches';

            // Selected Day
            document.getElementById('workout-selected-day').innerText = `${state.selectedWorkoutDay} Workout`;
            
            const daySchedule = workoutPlan.schedule.find(s => s.day === state.selectedWorkoutDay);
            const listContainer = document.getElementById('exercise-list');
            listContainer.innerHTML = '';

            if (!daySchedule || !daySchedule.exercises || daySchedule.exercises.length === 0) {
                document.getElementById('workout-focus-tag').innerText = 'Rest Day';
                listContainer.innerHTML = `
                    <div class="glass-card text-center" style="padding: 3rem;">
                        <i class="fa-solid fa-mug-hot" style="font-size: 3rem; color: var(--text-muted); margin-bottom: 1rem;"></i>
                        <h4>Active Recovery / Rest Day</h4>
                        <p class="subtitle">Give your muscle tissues time to reconstruct and strengthen.</p>
                    </div>
                `;
                return;
            }

            document.getElementById('workout-focus-tag').innerText = daySchedule.focus || 'Strength Session';

            daySchedule.exercises.forEach(ex => {
                const exerciseName = ex.name;
                const sets = ex.sets || 3;
                const reps = ex.reps || '12';
                const rest = ex.rest || '60s';

                // Choose alternative description depending on toggle selection
                let descriptionRow = '';
                if (state.workoutType === 'gym' && ex.gymAlternative) {
                    descriptionRow = `<div class="alt-route"><i class="fa-solid fa-circle-info"></i> Gym Alternative: ${ex.gymAlternative}</div>`;
                } else if (state.workoutType === 'home' && ex.gymAlternative) {
                    descriptionRow = `<div class="alt-route"><i class="fa-solid fa-house"></i> Home Alternative: Perform bodyweight reps</div>`;
                }

                const card = document.createElement('div');
                card.className = 'exercise-card glass-card';
                card.innerHTML = `
                    <h5>${exerciseName}</h5>
                    <span class="detail">Sets: <strong>${sets}</strong></span>
                    <span class="detail">Reps: <strong>${reps}</strong></span>
                    <span class="detail">Rest: <strong>${rest}</strong></span>
                    ${descriptionRow}
                `;
                listContainer.appendChild(card);
            });

        } catch (e) {
            console.error('Error rendering workout list', e);
        }
    }

    // ==========================================================================
    // Diet & Meal Planner controller
    // ==========================================================================
    async function loadMealData() {
        if (!state.plan) {
            try {
                state.plan = await api.getFitnessPlan();
            } catch (e) {
                return;
            }
        }
        renderMealPlan();
    }

    function renderMealPlan() {
        if (!state.plan || !state.plan.dietPlanJson) return;

        try {
            const parsed = JSON.parse(state.plan.dietPlanJson);
            const diet = parsed.dietPlan;

            document.getElementById('diet-cal-target-display').innerText = state.plan.caloriesTarget;

            // Breakfast
            document.getElementById('meal-time-b').innerText = diet.breakfast.timing || '08:00 AM';
            document.getElementById('meal-desc-b').innerText = diet.breakfast.food;
            document.getElementById('meal-macro-b').innerText = `Calories: ${diet.breakfast.calories} kcal | P: ${diet.breakfast.protein}g | C: ${diet.breakfast.carbs}g | F: ${diet.breakfast.fat}g`;

            // Morning Snack
            document.getElementById('meal-time-ms').innerText = diet.morningSnack.timing || '11:00 AM';
            document.getElementById('meal-desc-ms').innerText = diet.morningSnack.food;
            document.getElementById('meal-macro-ms').innerText = `Calories: ${diet.morningSnack.calories} kcal | P: ${diet.morningSnack.protein}g | C: ${diet.morningSnack.carbs}g | F: ${diet.morningSnack.fat}g`;

            // Lunch
            document.getElementById('meal-time-l').innerText = diet.lunch.timing || '01:30 PM';
            document.getElementById('meal-desc-l').innerText = diet.lunch.food;
            document.getElementById('meal-macro-l').innerText = `Calories: ${diet.lunch.calories} kcal | P: ${diet.lunch.protein}g | C: ${diet.lunch.carbs}g | F: ${diet.lunch.fat}g`;

            // Evening Snack
            document.getElementById('meal-time-es').innerText = diet.eveningSnack.timing || '05:00 PM';
            document.getElementById('meal-desc-es').innerText = diet.eveningSnack.food;
            document.getElementById('meal-macro-es').innerText = `Calories: ${diet.eveningSnack.calories} kcal | P: ${diet.eveningSnack.protein}g | C: ${diet.eveningSnack.carbs}g | F: ${diet.eveningSnack.fat}g`;

            // Dinner
            document.getElementById('meal-time-d').innerText = diet.dinner.timing || '08:00 PM';
            document.getElementById('meal-desc-d').innerText = diet.dinner.food;
            document.getElementById('meal-macro-d').innerText = `Calories: ${diet.dinner.calories} kcal | P: ${diet.dinner.protein}g | C: ${diet.dinner.carbs}g | F: ${diet.dinner.fat}g`;

            // Calculate aggregate targets
            const totalProtein = diet.breakfast.protein + diet.morningSnack.protein + diet.lunch.protein + diet.eveningSnack.protein + diet.dinner.protein;
            const totalCarbs = diet.breakfast.carbs + diet.morningSnack.carbs + diet.lunch.carbs + diet.eveningSnack.carbs + diet.dinner.carbs;
            const totalFats = diet.breakfast.fat + diet.morningSnack.fat + diet.lunch.fat + diet.eveningSnack.fat + diet.dinner.fat;

            // Update text readouts
            document.getElementById('amt-macro-p').innerText = `${totalProtein}g`;
            document.getElementById('amt-macro-c').innerText = `${totalCarbs}g`;
            document.getElementById('amt-macro-f').innerText = `${totalFats}g`;

            // Update progress bars widths
            const maxVal = totalProtein + totalCarbs + totalFats || 1;
            document.getElementById('bar-macro-p').style.width = `${(totalProtein / maxVal) * 100}%`;
            document.getElementById('bar-macro-c').style.width = `${(totalCarbs / maxVal) * 100}%`;
            document.getElementById('bar-macro-f').style.width = `${(totalFats / maxVal) * 100}%`;

            // Render Doughnut Chart
            renderMacroChart(totalProtein, totalCarbs, totalFats);

        } catch (e) {
            console.error('Diet rendering error', e);
        }
    }

    function renderMacroChart(p, c, f) {
        const ctx = document.getElementById('macroDoughnutChart').getContext('2d');
        
        if (state.macroChart) {
            state.macroChart.destroy();
        }

        state.macroChart = new Chart(ctx, {
            type: 'doughnut',
            data: {
                labels: ['Protein (g)', 'Carbohydrates (g)', 'Fats (g)'],
                datasets: [{
                    data: [p, c, f],
                    backgroundColor: ['#bd00ff', '#00f0ff', '#ff007a'],
                    borderColor: 'rgba(18, 14, 45, 0.8)',
                    borderWidth: 2
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: {
                        display: false // handled by bottom DOM list
                    }
                },
                cutout: '75%'
            }
        });
    }

    // ==========================================================================
    // Progress Log View & Analytics charting
    // ==========================================================================
    function setupProgressLogForm() {
        // Set default date to today
        document.getElementById('log-date').value = new Date().toISOString().split('T')[0];

        // Retrieve existing values when changing dates
        document.getElementById('log-date').addEventListener('change', async (e) => {
            const date = e.target.value;
            try {
                const logs = await api.getLogs();
                const matched = logs.find(l => l.logDate === date);
                if (matched) {
                    document.getElementById('log-weight').value = matched.currentWeight || '';
                    document.getElementById('log-water').value = matched.waterIntake || '';
                    document.getElementById('log-cal-consumed').value = matched.caloriesConsumed || '';
                    document.getElementById('log-cal-burned').value = matched.caloriesBurned || '';
                    document.getElementById('log-sleep').value = matched.sleepHours || '';
                    document.getElementById('log-workout-complete').checked = matched.workoutCompleted || false;

                    if (matched.bodyMeasurementsJson) {
                        const m = JSON.parse(matched.bodyMeasurementsJson);
                        document.getElementById('log-waist').value = m.waist || '';
                        document.getElementById('log-chest').value = m.chest || '';
                        document.getElementById('log-hips').value = m.hips || '';
                    }
                } else {
                    // Reset forms but keep date
                    document.getElementById('log-weight').value = '';
                    document.getElementById('log-water').value = '';
                    document.getElementById('log-cal-consumed').value = '';
                    document.getElementById('log-cal-burned').value = '';
                    document.getElementById('log-sleep').value = '';
                    document.getElementById('log-workout-complete').checked = false;
                    document.getElementById('log-waist').value = '';
                    document.getElementById('log-chest').value = '';
                    document.getElementById('log-hips').value = '';
                }
            } catch (err) {}
        });

        // Submit Logger
        document.getElementById('tracker-log-form').addEventListener('submit', async (e) => {
            e.preventDefault();
            const saveBtn = document.getElementById('btn-save-log');
            saveBtn.disabled = true;
            saveBtn.innerHTML = 'Saving... <i class="fa-solid fa-spinner fa-spin"></i>';

            const logDate = document.getElementById('log-date').value;
            const w = parseFloat(document.getElementById('log-weight').value);
            const wat = parseFloat(document.getElementById('log-water').value);
            const consumed = parseInt(document.getElementById('log-cal-consumed').value);
            const burned = parseInt(document.getElementById('log-cal-burned').value);
            const sleep = parseFloat(document.getElementById('log-sleep').value);
            const done = document.getElementById('log-workout-complete').checked;

            const waist = parseFloat(document.getElementById('log-waist').value);
            const chest = parseFloat(document.getElementById('log-chest').value);
            const hips = parseFloat(document.getElementById('log-hips').value);

            let measurementsJson = null;
            if (waist || chest || hips) {
                measurementsJson = JSON.stringify({ waist, chest, hips });
            }

            const data = {
                logDate,
                currentWeight: isNaN(w) ? null : w,
                waterIntake: isNaN(wat) ? null : wat,
                caloriesConsumed: isNaN(consumed) ? null : consumed,
                caloriesBurned: isNaN(burned) ? null : burned,
                sleepHours: isNaN(sleep) ? null : sleep,
                workoutCompleted: done,
                bodyMeasurementsJson: measurementsJson
            };

            const banner = document.getElementById('tracker-message');
            banner.style.display = 'none';

            try {
                await api.saveLog(data);
                banner.innerText = 'Progress entry successfully logged!';
                banner.className = 'message-banner success';
                banner.style.display = 'block';
                
                // Refresh analytics view
                await loadTrackerData();
                
                setTimeout(() => {
                    banner.style.display = 'none';
                    saveBtn.disabled = false;
                    saveBtn.innerHTML = 'Save Progress Entry <i class="fa-solid fa-floppy-disk"></i>';
                }, 1500);
            } catch (err) {
                banner.innerText = 'Logging failed: ' + err.message;
                banner.className = 'message-banner error';
                banner.style.display = 'block';
                saveBtn.disabled = false;
                saveBtn.innerHTML = 'Save Progress Entry <i class="fa-solid fa-floppy-disk"></i>';
            }
        });
    }

    async function loadTrackerData() {
        try {
            const logs = await api.getLogs();
            renderProgressCharts(logs);
            renderAverages(logs);
        } catch (e) {
            console.error('Could not load historical progress log metrics', e);
        }
    }

    function renderProgressCharts(logs) {
        const ctx = document.getElementById('weightHistoryChart').getContext('2d');
        
        // Extract chronological weights
        const sortedLogs = [...logs].sort((a, b) => new Date(a.logDate) - new Date(b.logDate));
        const filteredLogs = sortedLogs.filter(l => l.currentWeight != null);
        
        let labels = filteredLogs.map(l => l.logDate);
        let data = filteredLogs.map(l => l.currentWeight);

        if (filteredLogs.length === 0) {
            // Fill mock dates if empty
            labels = ['Start', 'Day 3', 'Day 5', 'Day 7'];
            data = [state.profile ? state.profile.weight : 70, null, null, null];
        }

        if (state.weightChart) {
            state.weightChart.destroy();
        }

        state.weightChart = new Chart(ctx, {
            type: 'line',
            data: {
                labels: labels,
                datasets: [{
                    label: 'Weight Progression (kg)',
                    data: data,
                    borderColor: '#00f0ff',
                    backgroundColor: 'rgba(0, 240, 255, 0.05)',
                    borderWidth: 2,
                    tension: 0.3,
                    fill: true,
                    spanGaps: true,
                    pointBackgroundColor: '#bd00ff',
                    pointBorderColor: 'white'
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: {
                        labels: {
                            color: '#a69ebd',
                            font: { family: 'Inter' }
                        }
                    }
                },
                scales: {
                    x: {
                        grid: { color: 'rgba(255, 255, 255, 0.05)' },
                        ticks: { color: '#a69ebd' }
                    },
                    y: {
                        grid: { color: 'rgba(255, 255, 255, 0.05)' },
                        ticks: { color: '#a69ebd' }
                    }
                }
            }
        });
    }

    function renderAverages(logs) {
        // Last 7 logs calculation
        const last7 = logs.slice(-7);
        if (last7.length === 0) return;

        let wSum = 0, cSum = 0, sSum = 0;
        let wCount = 0, cCount = 0, sCount = 0;

        last7.forEach(log => {
            if (log.waterIntake != null) { wSum += log.waterIntake; wCount++; }
            if (log.caloriesConsumed != null) { cSum += log.caloriesConsumed; cCount++; }
            if (log.sleepHours != null) { sSum += log.sleepHours; sCount++; }
        });

        document.getElementById('avg-water').innerText = wCount === 0 ? '0 ml' : `${Math.round(wSum / wCount)} ml`;
        document.getElementById('avg-calories').innerText = cCount === 0 ? '0 kcal' : `${Math.round(cSum / cCount)} kcal`;
        document.getElementById('avg-sleep').innerText = sCount === 0 ? '0 hrs' : `${Math.round((sSum / sCount) * 10) / 10} hrs`;
    }

    // ==========================================================================
    // Chatbot Panel Controller
    // ==========================================================================
    function setupChatbotControls() {
        // Input form send action
        document.getElementById('chat-send-form').addEventListener('submit', async (e) => {
            e.preventDefault();
            const input = document.getElementById('chat-input');
            const message = input.value.trim();
            if (!message) return;

            input.value = '';
            appendChatMessage('user', message);
            
            // Render typing dots
            const typingBubble = appendTypingIndicator();

            try {
                const reply = await api.sendMessage(message);
                typingBubble.remove();
                appendChatMessage('bot', reply.message);
            } catch (err) {
                typingBubble.remove();
                appendChatMessage('bot', 'Sorry, I failed to process that request: ' + err.message);
            }
        });

        // Click suggestions chips
        document.querySelectorAll('.chip').forEach(chip => {
            chip.addEventListener('click', () => {
                document.getElementById('chat-input').value = chip.innerText;
                document.getElementById('chat-send-form').dispatchEvent(new Event('submit'));
            });
        });
    }

    async function loadChatHistory() {
        try {
            const history = await api.getChatHistory();
            const container = document.getElementById('chat-messages');
            
            // Keep default initial message if empty
            if (history.length > 0) {
                container.innerHTML = '';
                history.forEach(msg => {
                    const sender = msg.sender === 'USER' ? 'user' : 'bot';
                    appendChatMessage(sender, msg.message, false);
                });
                scrollChatBottom();
            }
        } catch (e) {
            console.error('Chat history fetch failed', e);
        }
    }

    function appendChatMessage(sender, text, shouldScroll = true) {
        const container = document.getElementById('chat-messages');
        const card = document.createElement('div');
        card.className = `chat-message ${sender}`;
        
        const avatarIcon = sender === 'bot' ? 'robot' : 'circle-user';
        
        card.innerHTML = `
            <div class="msg-avatar"><i class="fa-solid fa-${avatarIcon}"></i></div>
            <div class="msg-bubble">
                <p>${text.replace(/\n/g, '<br>')}</p>
            </div>
        `;
        container.appendChild(card);
        if (shouldScroll) scrollChatBottom();
        return card;
    }

    function appendTypingIndicator() {
        const container = document.getElementById('chat-messages');
        const card = document.createElement('div');
        card.className = 'chat-message bot typing-indicator';
        card.innerHTML = `
            <div class="msg-avatar"><i class="fa-solid fa-robot"></i></div>
            <div class="msg-bubble">
                <div class="typing-dots">
                    <span></span>
                    <span></span>
                    <span></span>
                </div>
            </div>
        `;
        container.appendChild(card);
        scrollChatBottom();
        return card;
    }

    function scrollChatBottom() {
        const container = document.getElementById('chat-messages');
        container.scrollTop = container.scrollHeight;
    }

    // ==========================================================================
    // Monthly Consolidated Analysis Report Card
    // ==========================================================================
    async function loadReportData() {
        try {
            const data = await api.getMonthlyReport();
            
            // Populate metric readouts
            document.getElementById('rep-start-w').innerText = `${data.startingWeight} kg`;
            document.getElementById('rep-curr-w').innerText = `${data.currentWeight} kg`;
            
            const diff = data.weightDifference;
            const diffSpan = document.getElementById('rep-diff-w');
            diffSpan.innerText = diff > 0 ? `+${diff} kg` : `${diff} kg`;
            diffSpan.className = diff < 0 ? 'text-success' : (diff > 0 ? 'text-warning' : '');

            document.getElementById('rep-start-bmi').innerText = data.startingBmi;
            document.getElementById('rep-curr-bmi').innerText = data.currentBmi;

            // Consistency fills
            const wPct = data.workoutConsistency || 0;
            const dPct = data.dietConsistency || 0;

            document.getElementById('rep-workout-fill').style.width = `${wPct}%`;
            document.getElementById('rep-workout-pct').innerText = `${wPct}%`;

            document.getElementById('rep-diet-fill').style.width = `${dPct}%`;
            document.getElementById('rep-diet-pct').innerText = `${dPct}%`;

            // Suggestions
            document.getElementById('rep-ai-suggestions-txt').innerText = data.aiSuggestions;

        } catch (e) {
            console.error('Could not construct monthly report card metrics', e);
        }
    }
});
