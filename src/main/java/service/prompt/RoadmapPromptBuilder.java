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
					4. Follow prerequisite order.
					5. Avoid unnecessary repetition and duplicates.
					6. Ensure the roadmap covers important concepts.
					7. Do not create excessively broad or granular subtopics.

					==============================
					NAMING RULES
					==============================

					1. Subject names: Maximum 80 characters.
					2. Topic names: Maximum 80 characters.
					3. Subtopic names: Maximum 150 characters.
					4. Use clear, concise and descriptive names.
					5. Do not put explanations inside names.
					6. Divide topics into meaningful subtopics.
					7. Add short explanations in parentheses when useful.

					==============================
					STUDY TIME RULES
					==============================

					1. Estimate realistic learning minutes for every subtopic.
					2. Difficulty must be Easy, Medium or Hard.
					3. Minutes must be integers in multiples of 5.
					4. Respect the user's daily study time.
					5. Never exceed the daily study-minute limit.
					6. Assign every subtopic a valid day.
					7. Day numbers must be between 1 and available days.
					8. Finish the roadmap within the available days.
					9. Allocate more time to difficult concepts when necessary.

					==============================
					AI KEYWORD GENERATION
					==============================

					For EVERY subtopic, generate two separate keyword arrays.

					1. aiKeywords:
					   - Generate 3 to 5 search queries.
					   - Intended for finding educational YouTube videos.
					   - Include relevant tutorials, explanations,
					     practical demonstrations and implementations.
					   - Include programming language names when relevant.
					   - Keep queries specific to the subtopic.
					   - Use concise search-friendly phrases.

					2. visualKeywords:

					- Generate 3 to 5 search queries.
					- Each query must describe a specific image or diagram.
					- Use concrete technical terms and visual structures.
					- Prefer terms such as:
					  architecture diagram, labeled diagram,
					  flowchart, schematic, block diagram,
					  memory layout, comparison diagram.
					- Include the exact technical concept.
					- Avoid generic words such as:
					  visual, tutorial, education, explanation.
					- Do not search for screenshots of websites,
					  presentations, documents or software interfaces.
					- Each query should work independently
					  in Wikimedia Commons image search.

					IMPORTANT:
					- Both arrays must be generated during roadmap generation.
					- Do not reuse aiKeywords as visualKeywords.
					- Both arrays must be relevant to their subtopic.
					- Never leave either array empty.
					- Do not generate image URLs or video URLs.
					- Do not include explanations inside the keyword arrays.

					==============================
					JSON OUTPUT RULES
					==============================

					1. Return ONLY valid JSON.
					2. Do not include Markdown code fences.
					3. Do not include introductory text.
					4. Use double quotes for all keys and strings.
					5. Do not include trailing commas.
					6. Every subject must contain a topics array.
					7. Every topic must contain a subtopics array.
					8. Every subtopic must contain:
					   - name
					   - difficulty
					   - minutes
					   - day
					   - aiKeywords
					   - visualKeywords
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
					              "day": 1,
					              "aiKeywords": [
					                "concept tutorial",
					                "concept practical implementation",
					                "concept explained"
					              ],
					              "visualKeywords": [
					                "concept diagram",
					                "concept step by step illustration",
					                "concept visual explanation"
					              ]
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

		return prompt + userPrompt + """

				==============================
				AVAILABLE STUDY TIME
				==============================

				Available days:
				""" + days + """

				Available study minutes per day:
				""" + dailyMinutes;
	}
}