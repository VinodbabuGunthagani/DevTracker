package model;

import java.util.List;

public class AISubTopicResponse {

	private String name;
	private String difficulty;
	private int minutes;
	private int day;

	private List<String> aiKeywords;
	private List<String> visualKeywords;
	

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDifficulty() {
		return difficulty;
	}

	public void setDifficulty(String difficulty) {
		this.difficulty = difficulty;
	}

	public int getMinutes() {
		return minutes;
	}

	public void setMinutes(int minutes) {
		this.minutes = minutes;
	}

	public int getDay() {
		return day;
	}

	public void setDay(int day) {
		this.day = day;
	}

	public List<String> getAiKeywords() {
		return aiKeywords;
	}

	public void setAiKeywords(List<String> aiKeywords) {
		this.aiKeywords = aiKeywords;
	}

	public List<String> getVisualKeywords() {
		return visualKeywords;
	}

	public void setVisualKeywords(List<String> visualKeywords) {
		this.visualKeywords = visualKeywords;
	}
}