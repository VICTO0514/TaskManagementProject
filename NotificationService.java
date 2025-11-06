package service;

import java.util.List;
import model.Task;
import model.User;

public interface NotificationService {
    List<Task> getOverdueTasks(User user);
    List<Task> getTasksDueToday(User user);
    List<Task> getTasksDueTomorrow(User user);
    void showTaskReminders(User user); 
}