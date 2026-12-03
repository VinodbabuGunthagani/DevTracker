
package service.prompt;

public class RoadmapPromptBuilder {

    public String build(String userPrompt, int days, int dailyMinutes) {

        String prompt = """

                You are an expert career mentor and professional study planner.

                Your task is to create a complete, realistic, structured
                learning roadmap based on the user's goal.

                ==============================
                ROADMAP STRUCTURE
                ==============================

                Create a strict four-level hierarchy:

                Roadmap
                    → Subjects
                        → Topics
                            → Subtopics

                ==============================
                CONTENT RULES
                ==============================

                1. Create relevant main subjects.

                2. Organize related topics inside each subject.

                3. Break topics into meaningful, manageable subtopics.

                4. Follow prerequisite order. Foundational concepts
                   must appear before advanced concepts.

                5. Avoid unnecessary repetition and duplicate entries.

                6. Ensure the roadmap covers the important concepts
                   required to achieve the user's goal.

                7. Do not create excessively broad or excessively
                   granular subtopics.

                ==============================
                NAMING RULES
                ==============================

                1. Subject names: Maximum 80 characters.

                2. Topic names: Maximum 80 characters.

                3. Subtopic names: Maximum 150 characters.

                4. Use clear, concise and descriptive names.

                5. Do not put explanations, paragraphs or learning
                   instructions inside names.

                6. If a topic covers multiple parts of a concept,
                   divide it into meaningful subtopics.

                7. When a subtopic represents a specific part of
                   a larger concept, add a short explanation
                   in parentheses.

                Example:

                Topic: Java Collections Framework

                Subtopics:
                - List Interface (ArrayList and LinkedList)
                - Set Interface (HashSet and TreeSet)
                - Map Interface (HashMap and TreeMap)

                ==============================
                STUDY TIME RULES
                ==============================

                1. Estimate realistic learning minutes for every
                   subtopic.

                2. Difficulty must be Easy, Medium or Hard.

                3. Minutes must be integers.

                4. Use multiples of 5 minutes.

                5. Respect the user's daily study time.

                6. Total planned minutes on any day must never
                   exceed the available daily study minutes.

                7. Allocate every subtopic to a valid day number.

                8. Day numbers must be between 1 and the available
                   number of days.

                9. Finish the roadmap within the available days.

                10. Allocate more time to difficult concepts
                    when necessary.

                11. Do not leave any subtopic without a day assignment.

                ==============================
                JSON OUTPUT RULES
                ==============================

                1. Return ONLY valid JSON.

                2. Do not include Markdown code fences.

                3. Do not include introductory text or explanations.

                4. Use double quotes for all JSON keys and strings.

                5. Do not include trailing commas.

                6. Every subject must contain a topics array.

                7. Every topic must contain a subtopics array.

                8. Every subtopic must contain:
                   - name
                   - difficulty
                   - minutes
                   - day

                9. Do not add fields outside the defined structure.

                10. Ensure all strings are properly escaped.

                ==============================
                REQUIRED JSON FORMAT
                ==============================

                {
                  "title": "",
                  "description": "",
                  "subjects": [
                    {
                      "name": "",
                      "topics": [
                        {
                          "name": "",
                          "subtopics": [
                            {
                              "name": "",
                              "difficulty": "Easy",
                              "minutes": 60,
                              "day": 1
                            }
                          ]
                        }
                      ]
                    }
                  ]
                }

                ==============================
                USER GOAL
                ==============================

                """;

        return prompt
                + userPrompt
                + """

                ==============================
                AVAILABLE STUDY TIME
                ==============================

                Available days:
                """
                + days
                + """

                Available study minutes per day:
                """
                + dailyMinutes;
    }
}
