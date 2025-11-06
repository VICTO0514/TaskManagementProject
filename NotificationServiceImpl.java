package serviceImpl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Task;
import model.User;
import service.NotificationService;
import service.TaskService;

public class NotificationServiceImpl implements NotificationService {

    private TaskService taskService;

    public NotificationServiceImpl(TaskService taskService) {
        this.taskService = taskService;
    }

    @Override
    public List<Task> getOverdueTasks(User user) {
        List<Task> tasks = taskService.listTasksByUser(user);
        List<Task> overdue = new ArrayList<>();
        LocalDate today = LocalDate.now();
        
        for(Task t : tasks) {
        	 LocalDate due = t.getDueDate();
        	 if(due != null && !"DONE".equalsIgnoreCase(t.getTaskStatus()) && due.isBefore(today)) {
                 overdue.add(t);
             }
        }
        return overdue;
    }

    @Override
    public List<Task> getTasksDueToday(User user) {
        List<Task> tasks = taskService.listTasksByUser(user);
        LocalDate today = LocalDate.now();
        List<Task> todayTasks = new ArrayList<>();
        for(Task t : tasks) {
            LocalDate due = t.getDueDate();
            if(due != null && due.equals(today)) {
                todayTasks.add(t);
            }
        }
        return todayTasks;
    }
    
    @Override
    public List<Task> getTasksDueTomorrow(User user) {
        List<Task> tasks = taskService.listTasksByUser(user);
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<Task> tomorrowTasks = new ArrayList<>();
        for(Task t : tasks) {
            LocalDate due = t.getDueDate();
            if(due != null && due.equals(tomorrow)) {
                tomorrowTasks.add(t);
            }
        }
        return tomorrowTasks;
    }



    @Override
    public void showTaskReminders(User user) {
        List<Task> overdue = getOverdueTasks(user);
        List<Task> todayTasks = getTasksDueToday(user);
        List<Task> tomorrowTasks = getTasksDueTomorrow(user);

        System.out.println("\n -- TASK REMINDERS -- ");

        if(!overdue.isEmpty()) {
            System.out.println("Overdue Tasks:");
            for(Task t : overdue) {
                System.out.println("-- " + t.getTaskTitle() + " | Due: " + t.getDueDate());
            }
        }
        if(!todayTasks.isEmpty()) {
            System.out.println("Tasks due TODAY:");
            for(Task t : todayTasks) {
                System.out.println("-- " + t.getTaskTitle() + " | Due: " + t.getDueDate());
            }
        }

        if(!tomorrowTasks.isEmpty()) {
            System.out.println("Tasks due TOMORROW:");
            for(Task t : tomorrowTasks) {
                System.out.println("-- " + t.getTaskTitle() + " | Due: " + t.getDueDate());
            }
        }

        if(overdue.isEmpty() && todayTasks.isEmpty() && tomorrowTasks.isEmpty()) {
            System.out.println("No upcoming or overdue tasks.");
        }
    }
}
