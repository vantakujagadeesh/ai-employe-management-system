package com.ramakrishna.ems.employee_management_java8.dto;

import java.util.List;

/**
 * DTO for deserializing the OpenAI Chat Completions API response.
 * We only map the fields we need, ignoring the rest.
 */
public class AiResponse {

	private List<Choice> choices;

	public AiResponse() {
	}

	public List<Choice> getChoices() {
		return choices;
	}

	public void setChoices(List<Choice> choices) {
		this.choices = choices;
	}

	/**
	 * Extract the first text response from the AI.
	 */
	public String getFirstContent() {
		if (choices != null && !choices.isEmpty()) {
			return choices.get(0).getMessage().getContent();
		}
		return "No response from AI.";
	}

	public static class Choice {
		private Message message;

		public Choice() {
		}

		public Message getMessage() {
			return message;
		}

		public void setMessage(Message message) {
			this.message = message;
		}
	}

	public static class Message {
		private String role;
		private String content;

		public Message() {
		}

		public String getRole() {
			return role;
		}

		public void setRole(String role) {
			this.role = role;
		}

		public String getContent() {
			return content;
		}

		public void setContent(String content) {
			this.content = content;
		}
	}
}
