package model;

import java.time.LocalDate;

public class Task {
	
	private int taskId;
	private String taskTitle;
	private String taskDescription;
	private String taskStatus;
	private int projectId;
	private int assignedUserId;
	private LocalDate startDate;  
	private LocalDate dueDate; 
	
	public Task(int taskId,String taskTitle,String taskDescription,String taskStatus,int projectId,int assignedUserId) {
		this.taskId = taskId;
		this.taskTitle = taskTitle;
		this.taskDescription = taskDescription;
		this.taskStatus = taskStatus;
		this.projectId = projectId;
		this.assignedUserId = assignedUserId;
	}
	
	public Task() {}

	public int getTaskId() {
		return taskId;
	}
	public void setTaskId(int taskId) {
		this.taskId = taskId;
	}
	
	public String getTaskTitle() {
		return taskTitle;
	}
	public void setTaskTitle(String taskTitle) {
		this.taskTitle = taskTitle;
	}
	
	public String getTaskDescription() {
		return taskDescription;
	}
	public void setTaskDescription(String taskDescription) {
		this.taskDescription = taskDescription;
	}
	
	public String getTaskStatus() {
		return taskStatus;
	}
	public void setTaskStatus(String taskStatus) {
		this.taskStatus = taskStatus;
	}
	
	public int getProjectId() {
		return projectId;
	}
	public void setProjectId(int projectId) {
		this.projectId = projectId;
	}
	
	public int getAssignedUserId() {
		return assignedUserId;
	}
	public void setAssignedUserId(int assignedUserId) {
		this.assignedUserId = assignedUserId;
	}

    public LocalDate getStartDate() { 
    	return startDate; 
    }
    public void setStartDate(LocalDate startDate) { 
    	this.startDate = startDate; 
    }

    public LocalDate getDueDate() { 
    	return dueDate; 
    }
    public void setDueDate(LocalDate dueDate) { 
    	this.dueDate = dueDate; 
    }
	
	public String toString() {
		return "Task Title: " + taskTitle + ", Task Status: " + taskStatus;
	}
}


