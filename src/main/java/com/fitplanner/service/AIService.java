package com.fitplanner.service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fitplanner.model.ChatMessage;
import com.fitplanner.model.FitnessPlan;
import com.fitplanner.model.UserProfile;

@Service
public class AIService {

    private static final Logger logger = LoggerFactory.getLogger(AIService.class);

    @Value("${gemini.api.key:}")
    private String apiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    public FitnessPlan generateFitnessPlan(UserProfile profile) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            logger.info("Gemini API Key is missing. Triggering local rule-based generator fallback.");
            return generateLocalFitnessPlan(profile);
        }

        try {
            String prompt = buildPlanPrompt(profile);
            String responseText = callGemini(prompt);
            return parsePlanResponse(profile, responseText);
        } catch (Exception e) {
            logger.error("Failed to generate plan via Gemini API. Falling back to local engine.", e);
            return generateLocalFitnessPlan(profile);
        }
    }

    public String getChatbotResponse(UserProfile profile, List<ChatMessage> history, String userMessage) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            logger.info("Gemini API Key is missing. Using local rule-based chatbot assistant.");
            return getLocalChatbotResponse(profile, userMessage);
        }

        try {
            String prompt = buildChatPrompt(profile, history, userMessage);
            return callGemini(prompt);
        } catch (Exception e) {
            logger.error("Failed to call Gemini for chat. Using local fallback chatbot.", e);
            return getLocalChatbotResponse(profile, userMessage);
        }
    }

    // Call Gemini API via RestTemplate
    private String callGemini(String prompt) {
        String url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=" + apiKey;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Prepare request body structure
        Map<String, Object> part = new HashMap<>();
        part.put("text", prompt);

        Map<String, Object> parts = new HashMap<>();
        parts.put("parts", Collections.singletonList(part));

        Map<String, Object> content = new HashMap<>();
        content.put("contents", Collections.singletonList(parts));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(content, headers);
        ResponseEntity<Map> response = restTemplate.postForEntity(url, entity, Map.class);

        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            Map<?, ?> body = response.getBody();
            List<?> candidates = (List<?>) body.get("candidates");
            if (candidates != null && !candidates.isEmpty()) {
                Map<?, ?> candidate = (Map<?, ?>) candidates.get(0);
                Map<?, ?> contentObj = (Map<?, ?>) candidate.get("content");
                if (contentObj != null) {
                    List<?> partsList = (List<?>) contentObj.get("parts");
                    if (partsList != null && !partsList.isEmpty()) {
                        Map<?, ?> partObj = (Map<?, ?>) partsList.get(0);
                        return (String) partObj.get("text");
                    }
                }
            }
        }
        throw new RuntimeException("Empty response or unexpected format from Gemini API");
    }

    // Build the AI prompt for generating the plan
    private String buildPlanPrompt(UserProfile p) {
        return """
               You are a professional AI Fitness Coach and Nutritionist. Generate a highly personalized workout and meal plan. User Profile details:
               - Name: """ + p.getFullName() + "\n" +
                "- Age: " + p.getAge() + "\n" +
                "- Gender: " + p.getGender() + "\n" +
                "- Height: " + p.getHeight() + " cm\n" +
                "- Weight: " + p.getWeight() + " kg\n" +
                "- BMI: " + p.getBmi() + "\n" +
                "- Fitness Goal: " + p.getFitnessGoal() + "\n" +
                "- Activity Level: " + p.getActivityLevel() + "\n" +
                "- Medical Conditions: " + (p.getMedicalConditions() == null ? "None" : p.getMedicalConditions()) + "\n" +
                "- Food Preference: " + p.getFoodPreference() + "\n" +
                "- Workout Experience: " + p.getWorkoutExperience() + "\n\n" +
                "Respond ONLY with a valid raw JSON object (do not wrap in markdown or backticks like ```json). " +
                "The JSON must have this exact schema:\n" +
                "{\n" +
                "  \"caloriesTarget\": 2200,\n" +
                "  \"dietPlan\": {\n" +
                "    \"breakfast\": { \"food\": \"Description\", \"timing\": \"08:00 AM\", \"calories\": 450, \"protein\": 30, \"carbs\": 50, \"fat\": 12 },\n" +
                "    \"morningSnack\": { \"food\": \"Description\", \"timing\": \"11:00 AM\", \"calories\": 200, \"protein\": 10, \"carbs\": 25, \"fat\": 5 },\n" +
                "    \"lunch\": { \"food\": \"Description\", \"timing\": \"01:30 PM\", \"calories\": 650, \"protein\": 40, \"carbs\": 70, \"fat\": 18 },\n" +
                "    \"eveningSnack\": { \"food\": \"Description\", \"timing\": \"05:00 PM\", \"calories\": 200, \"protein\": 15, \"carbs\": 20, \"fat\": 4 },\n" +
                "    \"dinner\": { \"food\": \"Description\", \"timing\": \"08:00 PM\", \"calories\": 500, \"protein\": 35, \"carbs\": 40, \"fat\": 15 }\n" +
                "  },\n" +
                "  \"workoutPlan\": {\n" +
                "    \"warmup\": \"Brief warm-up description\",\n" +
                "    \"cooldown\": \"Brief cool-down description\",\n" +
                "    \"schedule\": [\n" +
                "      {\n" +
                "        \"day\": \"Monday\",\n" +
                "        \"focus\": \"e.g., Chest & Triceps / Fullbody / Cardio\",\n" +
                "        \"exercises\": [\n" +
                "          { \"name\": \"Exercise Name\", \"sets\": 4, \"reps\": \"10-12\", \"rest\": \"60s\", \"gymAlternative\": \"Gym alternative description if home or vice versa\" }\n" +
                "        ]\n" +
                "      }\n" +
                "      // add entries for Monday through Sunday\n" +
                "    ]\n" +
                "  }\n" +
                "}";
    }

    // Parse the API JSON response
    private FitnessPlan parsePlanResponse(UserProfile profile, String text) {
        String json = text.trim();
        // Remove potential markdown wrappers
        if (json.startsWith("```")) {
            int firstLineBreak = json.indexOf("\n");
            int lastBackticks = json.lastIndexOf("```");
            if (firstLineBreak != -1 && lastBackticks != -1) {
                json = json.substring(firstLineBreak, lastBackticks).trim();
            }
        }

        // Quick check to confirm it starts with {
        if (!json.startsWith("{")) {
            throw new IllegalArgumentException("Response is not JSON: " + json);
        }

        // Basic manual extraction of caloriesTarget to save in database column
        int caloriesTarget = 2000;
        try {
            int targetIdx = json.indexOf("\"caloriesTarget\"");
            if (targetIdx != -1) {
                int colonIdx = json.indexOf(":", targetIdx);
                int commaIdx = json.indexOf(",", colonIdx);
                if (colonIdx != -1 && commaIdx != -1) {
                    String calStr = json.substring(colonIdx + 1, commaIdx).trim();
                    caloriesTarget = Integer.parseInt(calStr.replaceAll("[^0-9]", ""));
                }
            }
        } catch (NumberFormatException e) {
            logger.warn("Could not extract caloriesTarget from JSON", e);
        }

        // Split into diet and workout components
        String dietPlanJson;
        String workoutPlanJson;
        
        int dietIdx = json.indexOf("\"dietPlan\"");
        int workoutIdx = json.indexOf("\"workoutPlan\"");

        if (dietIdx != -1 && workoutIdx != -1) {
            if (dietIdx < workoutIdx) {
                dietPlanJson = "{" + json.substring(dietIdx, workoutIdx).trim();
                if (dietPlanJson.endsWith(",")) {
                    dietPlanJson = dietPlanJson.substring(0, dietPlanJson.length() - 1);
                }
                dietPlanJson = dietPlanJson + "}";
                workoutPlanJson = "{" + json.substring(workoutIdx);
            } else {
                workoutPlanJson = "{" + json.substring(workoutIdx, dietIdx).trim();
                if (workoutPlanJson.endsWith(",")) {
                    workoutPlanJson = workoutPlanJson.substring(0, workoutPlanJson.length() - 1);
                }
                workoutPlanJson = workoutPlanJson + "}";
                dietPlanJson = "{" + json.substring(dietIdx);
            }
        } else {
            // Fallback: store whole JSON or default
            dietPlanJson = json;
            workoutPlanJson = json;
        }

        FitnessPlan plan = new FitnessPlan();
        plan.setUser(profile.getUser());
        plan.setCaloriesTarget(caloriesTarget);
        plan.setDietPlanJson(dietPlanJson);
        plan.setWorkoutPlanJson(workoutPlanJson);
        return plan;
    }

    // Build chatbot prompt
    private String buildChatPrompt(UserProfile profile, List<ChatMessage> history, String message) {
        StringBuilder prompt = new StringBuilder("You are an expert AI Fitness Assistant. You are chatting with the user ")
                .append(profile.getFullName()).append(". Here are their details for personalized context:\n")
                .append("- Age: ").append(profile.getAge()).append("\n")
                .append("- Goal: ").append(profile.getFitnessGoal()).append("\n")
                .append("- Activity Level: ").append(profile.getActivityLevel()).append("\n")
                .append("- Diet preference: ").append(profile.getFoodPreference()).append("\n")
                .append("- BMI: ").append(profile.getBmi()).append("\n")
                .append("- Experience: ").append(profile.getWorkoutExperience()).append("\n")
                .append("- Medical: ").append(profile.getMedicalConditions() != null ? profile.getMedicalConditions() : "None").append("\n\n");

        prompt.append("Here is the chat history:\n");
        for (ChatMessage m : history) {
            prompt.append(m.getSender()).append(": ").append(m.getMessage()).append("\n");
        }
        prompt.append("USER: ").append(message).append("\n");
        prompt.append("AI: Please reply in 2-4 sentences max, keeping it actionable and friendly.");
        return prompt.toString();
    }

    // ----------------------------------------------------
    // LOCAL FALLBACK GENERATOR ENGINE
    // ----------------------------------------------------
    private FitnessPlan generateLocalFitnessPlan(UserProfile profile) {
        // Calculate maintenance calories (Harris-Benedict equation)
        double bmr;
        if ("Male".equalsIgnoreCase(profile.getGender())) {
            bmr = 88.362 + (13.397 * profile.getWeight()) + (4.799 * profile.getHeight()) - (5.677 * profile.getAge());
        } else {
            bmr = 447.593 + (9.247 * profile.getWeight()) + (3.098 * profile.getHeight()) - (4.330 * profile.getAge());
        }

        double multiplier = 1.2;
        switch (profile.getActivityLevel()) {
            case "Lightly Active": multiplier = 1.375; break;
            case "Moderately Active": multiplier = 1.55; break;
            case "Very Active": multiplier = 1.725; break;
            case "Extra Active": multiplier = 1.9; break;
        }

        double maintenance = bmr * multiplier;
        int caloriesTarget = (int) maintenance;

        if ("Weight Loss".equalsIgnoreCase(profile.getFitnessGoal())) {
            caloriesTarget -= 500;
            if (caloriesTarget < 1200) caloriesTarget = 1200;
        } else if ("Weight Gain".equalsIgnoreCase(profile.getFitnessGoal())) {
            caloriesTarget += 500;
        }

        String dietJson = buildLocalDietPlanJson(profile, caloriesTarget);
        String workoutJson = buildLocalWorkoutPlanJson(profile);

        FitnessPlan plan = new FitnessPlan();
        plan.setUser(profile.getUser());
        plan.setCaloriesTarget(caloriesTarget);
        plan.setDietPlanJson(dietJson);
        plan.setWorkoutPlanJson(workoutJson);
        return plan;
    }

    private String buildLocalDietPlanJson(UserProfile p, int calories) {
        String pref = p.getFoodPreference(); // Vegetarian, Non-Vegetarian, Vegan
        boolean isLoss = "Weight Loss".equalsIgnoreCase(p.getFitnessGoal());

        // Construct high-quality foods depending on preference
        String bFood, lFood, dFood, s1Food, s2Food;
        if ("Vegan".equalsIgnoreCase(pref)) {
            bFood = isLoss ? "Oatmeal with almond milk, chia seeds, and berries" : "Tofu scramble with spinach, avocado, and toasted whole wheat bread";
            s1Food = "A handful of mixed nuts (almonds, walnuts) and an apple";
            lFood = isLoss ? "Quinoa salad with mixed vegetables, chickpeas, and lemon dressing" : "Brown rice, lentil curry, steamed broccoli, and avocado";
            s2Food = "Carrot sticks with hummus";
            dFood = isLoss ? "Baked tofu with roasted asparagus and sweet potato mash" : "Tempeh stir-fry with brown rice, edamame, and sesame seeds";
        } else if ("Vegetarian".equalsIgnoreCase(pref)) {
            bFood = isLoss ? "Greek yogurt with honey, oats, and sliced banana" : "Paneer bhurji (scrambled cottage cheese) with whole wheat parathas";
            s1Food = "Apple slices with peanut butter";
            lFood = isLoss ? "Mixed green salad with grilled cottage cheese (paneer) and vinaigrette" : "Brown rice, dal fry, paneer butter masala, and sautéed greens";
            s2Food = "Roasted chickpeas or mixed berries";
            dFood = isLoss ? "Stir-fried vegetables with tofu and a small baked sweet potato" : "Lentil soup with grilled paneer, sweet potatoes, and mixed seeds";
        } else { // Non-Vegetarian
            bFood = isLoss ? "Egg white omelet (3 eggs) with spinach and toast" : "Scrambled eggs (3 whole eggs) with avocado, toast, and orange juice";
            s1Food = "Greek yogurt with a handful of almonds";
            lFood = isLoss ? "Grilled chicken breast, quinoa, and steamed broccoli" : "Brown rice, grilled chicken breast, hard-boiled eggs, and mixed salad";
            s2Food = "Protein shake and a banana";
            dFood = isLoss ? "Baked salmon, asparagus, and a side of green beans" : "Grilled beef or fish, sweet potato wedges, and mixed salad with olive oil";
        }

        // Calculate macro breakdown
        double proteinP = isLoss ? 0.35 : 0.25;
        double fatP = 0.25;
        double carbP = 1.0 - proteinP - fatP;

        int proteinG = (int) ((calories * proteinP) / 4);
        int carbsG = (int) ((calories * carbP) / 4);
        int fatG = (int) ((calories * fatP) / 9);

        // Meal splits
        int bCal = (int) (calories * 0.25);
        int s1Cal = (int) (calories * 0.10);
        int lCal = (int) (calories * 0.30);
        int s2Cal = (int) (calories * 0.10);
        int dCal = (int) (calories * 0.25);

        return "{\n" +
                "  \"dietPlan\": {\n" +
                "    \"breakfast\": { \"food\": \"" + bFood + "\", \"timing\": \"08:00 AM\", \"calories\": " + bCal + ", \"protein\": " + (int)(proteinG * 0.25) + ", \"carbs\": " + (int)(carbsG * 0.25) + ", \"fat\": " + (int)(fatG * 0.25) + " },\n" +
                "    \"morningSnack\": { \"food\": \"" + s1Food + "\", \"timing\": \"11:00 AM\", \"calories\": " + s1Cal + ", \"protein\": " + (int)(proteinG * 0.10) + ", \"carbs\": " + (int)(carbsG * 0.10) + ", \"fat\": " + (int)(fatG * 0.10) + " },\n" +
                "    \"lunch\": { \"food\": \"" + lFood + "\", \"timing\": \"01:30 PM\", \"calories\": " + lCal + ", \"protein\": " + (int)(proteinG * 0.30) + ", \"carbs\": " + (int)(carbsG * 0.30) + ", \"fat\": " + (int)(fatG * 0.30) + " },\n" +
                "    \"eveningSnack\": { \"food\": \"" + s2Food + "\", \"timing\": \"05:00 PM\", \"calories\": " + s2Cal + ", \"protein\": " + (int)(proteinG * 0.10) + ", \"carbs\": " + (int)(carbsG * 0.10) + ", \"fat\": " + (int)(fatG * 0.10) + " },\n" +
                "    \"dinner\": { \"food\": \"" + dFood + "\", \"timing\": \"08:00 PM\", \"calories\": " + dCal + ", \"protein\": " + (int)(proteinG * 0.25) + ", \"carbs\": " + (int)(carbsG * 0.25) + ", \"fat\": " + (int)(fatG * 0.25) + " }\n" +
                "  }\n" +
                "}";
    }

    private String buildLocalWorkoutPlanJson(UserProfile p) {
        boolean isLoss = "Weight Loss".equalsIgnoreCase(p.getFitnessGoal());

        String warmup = "5-10 minutes of dynamic stretching (jumping jacks, arm circles, leg swings)";
        String cooldown = "5-10 minutes of static stretching focusing on major muscle groups";

        // Exercise definitions
        String cardExercises = "[\n" +
                "          { \"name\": \"Jumping Jacks\", \"sets\": 3, \"reps\": \"45 sec\", \"rest\": \"30s\", \"gymAlternative\": \"Treadmill Jogging\" },\n" +
                "          { \"name\": \"Bodyweight Squats\", \"sets\": 3, \"reps\": \"15\", \"rest\": \"45s\", \"gymAlternative\": \"Leg Press Machine\" },\n" +
                "          { \"name\": \"Push-Ups\", \"sets\": 3, \"reps\": \"10-12\", \"rest\": \"45s\", \"gymAlternative\": \"Chest Press Machine\" },\n" +
                "          { \"name\": \"Plank Hold\", \"sets\": 3, \"reps\": \"45 sec\", \"rest\": \"30s\", \"gymAlternative\": \"Plank with Weight Plate\" }\n" +
                "        ]";

        String strExercises = "[\n" +
                "          { \"name\": \"Goblet Squats (using water jug/dumbbell)\", \"sets\": 4, \"reps\": \"12\", \"rest\": \"60s\", \"gymAlternative\": \"Barbell Squats\" },\n" +
                "          { \"name\": \"Push-Ups (or Incline Push-Ups)\", \"sets\": 4, \"reps\": \"12\", \"rest\": \"60s\", \"gymAlternative\": \"Flat Dumbbell Bench Press\" },\n" +
                "          { \"name\": \"Single-Arm Dumbbell Row\", \"sets\": 4, \"reps\": \"12 per side\", \"rest\": \"60s\", \"gymAlternative\": \"Lat Pulldowns\" },\n" +
                "          { \"name\": \"Lying Glute Bridges\", \"sets\": 3, \"reps\": \"15\", \"rest\": \"45s\", \"gymAlternative\": \"Weighted Hip Thrusts\" }\n" +
                "        ]";

        String cardioWalking = "[\n" +
                "          { \"name\": \"Brisk Walking\", \"sets\": 1, \"reps\": \"30 mins\", \"rest\": \"N/A\", \"gymAlternative\": \"Incline Treadmill Walk\" },\n" +
                "          { \"name\": \"Mountain Climbers\", \"sets\": 3, \"reps\": \"30 sec\", \"rest\": \"30s\", \"gymAlternative\": \"Elliptical Trainer\" }\n" +
                "        ]";

        // Structure a 7-day schedule
        return "{\n" +
                "  \"workoutPlan\": {\n" +
                "    \"warmup\": \"" + warmup + "\",\n" +
                "    \"cooldown\": \"" + cooldown + "\",\n" +
                "    \"schedule\": [\n" +
                "      {\n" +
                "        \"day\": \"Monday\",\n" +
                "        \"focus\": \"" + (isLoss ? "Full Body Cardio & Endurance" : "Lower Body Strength") + "\",\n" +
                "        \"exercises\": " + (isLoss ? cardExercises : strExercises) + "\n" +
                "      },\n" +
                "      {\n" +
                "        \"day\": \"Tuesday\",\n" +
                "        \"focus\": \"" + (isLoss ? "Active Recovery: Brisk Walk" : "Upper Body Push (Chest/Shoulders)") + "\",\n" +
                "        \"exercises\": " + (isLoss ? cardioWalking : strExercises) + "\n" +
                "      },\n" +
                "      {\n" +
                "        \"day\": \"Wednesday\",\n" +
                "        \"focus\": \"Rest Day\",\n" +
                "        \"exercises\": []\n" +
                "      },\n" +
                "      {\n" +
                "        \"day\": \"Thursday\",\n" +
                "        \"focus\": \"" + (isLoss ? "Core & Lower Body Conditioning" : "Upper Body Pull (Back/Arms)") + "\",\n" +
                "        \"exercises\": " + (isLoss ? cardExercises : strExercises) + "\n" +
                "      },\n" +
                "      {\n" +
                "        \"day\": \"Friday\",\n" +
                "        \"focus\": \"" + (isLoss ? "Fat Burn Interval Workout" : "Full Body Hypertrophy") + "\",\n" +
                "        \"exercises\": " + (isLoss ? cardExercises : strExercises) + "\n" +
                "      },\n" +
                "      {\n" +
                "        \"day\": \"Saturday\",\n" +
                "        \"focus\": \"Active Recovery: Light Walking\",\n" +
                "        \"exercises\": " + cardioWalking + "\n" +
                "      },\n" +
                "      {\n" +
                "        \"day\": \"Sunday\",\n" +
                "        \"focus\": \"Rest Day\",\n" +
                "        \"exercises\": []\n" +
                "      }\n" +
                "    ]\n" +
                "  }\n" +
                "}";
    }

    private String getLocalChatbotResponse(UserProfile profile, String msg) {
        String input = msg == null ? "" : msg.toLowerCase();
        String name = getFirstName(profile);
        String goal = safeValue(profile.getFitnessGoal(), "your goal");
        String exp = safeValue(profile.getWorkoutExperience(), "current");

        if (hasAny(input, "fever", "temperature", "flu", "cold", "sick", "ill")) {
            return "Hi " + name + ", if you have a fever, pause workouts and focus on rest, fluids, and light food such as soup, rice, fruit, or curd if tolerated. " +
                    "You can use acetaminophen/paracetamol or ibuprofen as directed on the label if you can take them safely, but avoid mixing medicines without checking the ingredients. " +
                    "Get medical help urgently if your temperature is 103 F / 39.4 C or higher, fever lasts more than 3 days, or you have chest pain, breathing trouble, confusion, stiff neck, seizure, severe dehydration, persistent vomiting, or rash.";
        }

        if (hasAny(input, "headache", "migraine")) {
            return "For a headache, first drink water, eat something light if you skipped food, rest your eyes, and avoid intense exercise today. " +
                    "If it is severe, sudden, follows a head injury, comes with fever/stiff neck/confusion/vision changes, or keeps returning, please contact a healthcare professional.";
        }

        if (hasAny(input, "stomach", "vomit", "vomiting", "diarrhea", "loose motion", "nausea")) {
            return "For stomach upset, hydrate slowly with water or ORS, eat bland foods like rice, banana, toast, curd, or soup, and avoid oily/spicy foods and heavy workouts. " +
                    "Seek medical help if there is blood, severe abdominal pain, signs of dehydration, repeated vomiting, high fever, or symptoms lasting more than 24-48 hours.";
        }

        if (hasAny(input, "chest pain", "breathing", "shortness of breath", "faint", "fainting")) {
            return "Chest pain, fainting, or breathing difficulty can be serious. Stop activity, sit upright, and seek urgent medical care now, especially if symptoms are severe, new, or come with sweating, dizziness, nausea, or pain spreading to the arm, jaw, back, or shoulder.";
        }

        if (hasAny(input, "pain", "injury", "sprain", "knee", "back pain", "shoulder", "ankle")) {
            return "Do not train through sharp or worsening pain. Rest the area, use ice for the first 24-48 hours, keep movement gentle, and avoid heavy lifting until pain improves. " +
                    "If you cannot bear weight, have swelling, numbness, deformity, fever, or pain lasting more than a few days, get checked by a clinician.";
        }

        if (hasAny(input, "lose weight", "weight loss", "burn fat", "belly fat", "fat loss", "slim")) {
            return "For weight loss, the key is a steady calorie deficit, not crash dieting. Keep protein high, fill half your plate with vegetables, walk 7,000-10,000 steps if possible, and strength train 3-4 days per week so you lose fat while protecting muscle. " +
                    "Belly fat reduces through overall fat loss; spot reduction exercises alone will not remove it.";
        }

        if (hasAny(input, "gain weight", "weight gain", "build muscle", "muscle gain", "bulk")) {
            return "For muscle gain, eat a small calorie surplus and train with progressive overload. Aim for about 1.6-2.2 g protein per kg body weight daily, sleep 7-9 hours, and focus on compound lifts like squats, presses, rows, deadlifts, and pull variations. " +
                    "Increase weight or reps gradually instead of changing exercises every day.";
        }

        if (hasAny(input, "protein", "how much protein")) {
            return "A practical protein target is 1.6-2.2 g per kg body weight if you train regularly, or about 1.2-1.6 g/kg for general fitness. " +
                    "Spread it across 3-5 meals using eggs, chicken, fish, paneer, tofu, dal, Greek yogurt, beans, or whey if it suits you.";
        }

        if (hasAny(input, "after workout", "post workout", "eat after", "pre workout", "before workout")) {
            return "Before training, eat easy carbs plus some protein 1-3 hours earlier, such as banana with yogurt, oats, or toast with eggs. " +
                    "After training, have protein plus carbs within a few hours, such as rice with dal/paneer/chicken, eggs with toast, Greek yogurt with fruit, or a protein shake and banana.";
        }

        if (hasAny(input, "breakfast", "lunch", "dinner", "meal", "diet", "food", "nutrition")) {
            return "Build meals with this simple plate method: half vegetables or fruit, one quarter protein, one quarter carbs, plus a small amount of healthy fat. " +
                    "For your " + goal + " goal, keep meals consistent and choose foods you can repeat: dal/rice/curd, eggs/toast/fruit, chicken or paneer with roti, vegetables, and nuts in controlled portions.";
        }

        if (hasAny(input, "water", "hydrate", "hydration", "thirst")) {
            return "For hydration, aim around " + profile.getWaterIntakeGoal() + " ml water daily, then add more if you sweat, train hard, or the weather is hot. " +
                    "Pale-yellow urine is a useful sign for most people; include electrolytes or ORS if you are sweating heavily, vomiting, or having diarrhea.";
        }

        if (hasAny(input, "sleep", "tired", "fatigue", "energy", "lazy")) {
            return "For better energy, prioritize 7-9 hours of sleep, morning sunlight, regular meals, and daily movement. " +
                    "Avoid caffeine late in the day, keep screens away near bedtime, and reduce workout intensity if you feel unusually tired for several days.";
        }

        if (hasAny(input, "rest", "recovery", "sore", "soreness", "exercise every day", "how many days")) {
            return "Recovery is part of progress. At a " + exp + " level, train 3-5 days per week, keep at least 1-2 easier days, and use light walking or stretching when sore. " +
                    "If soreness is sharp, one-sided, or affects your normal movement, rest that area instead of forcing another hard session.";
        }

        if (hasAny(input, "workout", "exercise", "training", "gym", "home workout", "cardio")) {
            return "A balanced routine should include strength training, cardio, mobility, and recovery. " +
                    "For " + goal + ", start with 3 full-body strength sessions per week, 2-3 light cardio or walking sessions, and 5-10 minutes of warm-up before every workout.";
        }

        if (hasAny(input, "supplement", "creatine", "whey", "multivitamin")) {
            return "Supplements are optional; food, sleep, and training matter most. Whey can help if you struggle to hit protein, and creatine monohydrate 3-5 g daily is commonly used for strength training. " +
                    "Avoid supplements if you have kidney disease, are pregnant, take interacting medicines, or your doctor has advised against them.";
        }

        if (hasAny(input, "tip", "tips", "anything", "healthy", "health", "habit", "routine")) {
            return "Here are 5 useful health habits: walk at least 20-30 minutes daily, eat protein with every meal, drink enough water, sleep 7-9 hours, and keep ultra-processed snacks occasional instead of daily. " +
                    "For fitness progress, track one or two habits at a time so you can stay consistent instead of trying to change everything in one day.";
        }

        return "Hi " + name + ", I can help with health, diet, workouts, sleep, recovery, hydration, weight loss, muscle gain, and basic symptom guidance. " +
                "Ask me your exact question, for example: what should I eat today, how do I reduce belly fat, what workout should I do, or what should I do if I have fever?";
    }

    private boolean hasAny(String input, String... keywords) {
        for (String keyword : keywords) {
            if (input.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private String getFirstName(UserProfile profile) {
        String fullName = profile.getFullName();
        if (fullName == null || fullName.isBlank()) {
            return "there";
        }
        return fullName.trim().split("\\s+")[0];
    }

    private String safeValue(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }
}
