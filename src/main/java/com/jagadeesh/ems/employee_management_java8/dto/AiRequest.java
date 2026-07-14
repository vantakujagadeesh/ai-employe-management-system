package com.ramakrishna.ems.employee_management_java8.dto;

import java.util.List;

/**
 * DTO classes for communicating with the OpenAI Chat Completions API.
 * These mirror the JSON structure expected by the API.
 */
public class AiRequest {

	private String model;
	private List<Message> messages;
	private double temperature;

	public AiRequest() {
	}

	public AiRequest(String model, List<Message> messages, double temperature) {
		this.model = model;
		this.messages = messages;
		this.temperature = temperature;
	}

	public String getModel() {
		return model;
	}

	public void setModel(String model) {
		this.model = model;
	}

	public List<Message> getMessages() {
		return messages;
	}

	public void setMessages(List<Message> messages) {
		this.messages = messages;
	}

	public double getTemperature() {
		return temperature;
	}

	public void setTemperature(double temperature) {
		this.temperature = temperature;
	}

	/**
	 * Represents a single message in the ChatGPT conversation format.
	 * Role can be "system", "user", or "assistant".
	 */
	public static class Message {
		private String role;
		private String content;

		public Message() {
		}

		public Message(String role, String content) {
			this.role = role;
			this.content = content;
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
