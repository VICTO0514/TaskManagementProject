package Controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import DAO.ProjectDAO;
import DAO.ProjectUserDAO;
import DAO.UserDAO;
import DAOFactor.DAOFactory;
import model.Project;
import model.ProjectUser;
import model.Task;
import model.User;
import service.ProjectService;
import service.ProjectUserService;
import service.UserService;
import service.TaskService;
import service.NotificationService;
import serviceImpl.NotificationServiceImpl;
import serviceImpl.ProjectServiceImpl;
import serviceImpl.ProjectUserServiceImpl;	
import serviceImpl.TaskServiceImpl;
import serviceImpl.UserServiceImpl;
public class AppController {
	
	
	private Scanner sc =  new Scanner(System.in);
	
	private UserService userService = new UserServiceImpl(DAOFactory.getUserDAO());
	private ProjectService projectService = new ProjectServiceImpl(DAOFactory.getProjectDAO(),DAOFactory.getProjectUserDAO());
	private ProjectUserService projectUserService = new ProjectUserServiceImpl(DAOFactory.getProjectUserDAO(),DAOFactory.getUserDAO(),DAOFactory.getProjectDAO());
	private TaskService taskService = new TaskServiceImpl(DAOFactory.getTaskDAO(),new UserServiceImpl(DAOFactory.getUserDAO()));
	
	private ProjectUserDAO projectUserDAO = DAOFactory.getProjectUserDAO();
	private UserDAO userDao = DAOFactory.getUserDAO();
	private ProjectDAO projectDao = DAOFactory.getProjectDAO();
	
	private NotificationService notificationService = new NotificationServiceImpl(taskService);
	
	public void initialize() {
	    List<User> users = userDao.getAllUsers(); 
	    if (users == null || users.isEmpty()) {
	        System.out.println("No users found! Create a Global Admin first.");
	        
	        System.out.print("Name: ");
	        String name = sc.nextLine();
	        System.out.print("Email: ");
	        String email = sc.nextLine();
	        System.out.print("Password: ");
	        String pass = sc.nextLine();

	        User admin = new User();
	        admin.setName(name);
	        admin.setEmail(email);
	        admin.setPassword(pass);
	        admin.setRole("ADMIN");

	        userService.createUser(null, admin); 
	        System.out.println("Global Admin created successfully!\n");
	    }
	}

	
	private User currentUser;
	
	public void loginUser() {
		while(true) {
			System.out.println("---- LOGIN ----\n");
		    System.out.print("Email: ");
		    String email = sc.nextLine();
		    System.out.print("Password: ");
		    String pass = sc.nextLine();
		
	    	this.currentUser = userService.login(email,pass);
		
		    if(currentUser == null) {
			    System.out.println("Invalid Credentails.");
		    }
	    	else {
		        System.out.println("Welcome: " + currentUser.getName() + "(" + currentUser.getRole() + ")");
		        System.out.println();
                notificationService.showTaskReminders(currentUser);
	            start();
	            break; 
		    }
	    }
	}
		
	public void start() {
			
        while(true) {
			
			printMenu();
			
			int o = 0;
			String r = sc.nextLine();

			try {
			    o = Integer.parseInt(r);
			} catch (NumberFormatException e) {
			    System.out.println("Invalid input! please enter numbers only.\n");
			    continue;
			}

			switch(o) {
			case 1: createUser();
			break;
			case 2: createProject();
			break;
			case 3: assignUser();
			break;
			case 4: listUsersByProject();
			break;
			case 5: listProjectsByUser();
			break;
			case 6: createTask();
			break;
			case 7: updateTask();
			break;
			case 8: deleteTask();
			break;
			case 9: listTasksByProject();
			break;
			case 10:listTasksByUser(); 
			break;
			case 11:deleteProject();
			break;
			case 12: deleteUser();
			break;
			case 0: return;
			
			default: System.out.println("Invalid Option!");
			}
	    }
	}
		
		
	private void printMenu() {
		System.out.println("---- MENU ----\n");
		
		if(currentUser.getIsGlobalAdmin()) {
			System.out.println("1. CREATE ADMIN/USER");
	        System.out.println("2. CREATE PROJECT");
	        System.out.println("3. ASSIGN PROJECT TO USER");
	        System.out.println("4. LIST USERS IN PROJECTS");
	        System.out.println("5. LIST PROJECTS OF USERS");
	        System.out.println("6. CREATE TASK");
	        System.out.println("7. UPDATE TASK");
	        System.out.println("8. DELETE TASK");
	        System.out.println("9. LIST TASK BY PROJECT");
	        System.out.println("10. LIST TASK BY USER");
	        System.out.println("11. DELETE PROJECT");
	        System.out.println("12. DELETE USER");
		}
		else {
			switch(currentUser.getRole().toUpperCase()) { 
		    case "ADMIN" :
			System.out.println("1. CREATE USER");
	        System.out.println("2. CREATE PROJECT");
	        System.out.println("3. ASSIGN PROJECT TO USER");
	        System.out.println("4. LIST USERS IN MY PROJECTS");
	        System.out.println("5. LIST MY PROJECTS");
	        System.out.println("6. CREATE TASK");
	        System.out.println("7. UPDATE TASK");
	        System.out.println("8. UPDATE TASK");
	        System.out.println("9. LIST TASK IN MY PROJECT");
	        System.out.println("11. DELETE PROJECT");
	        System.out.println("12. DELETE USER");
	        break;
	        
		    case "USER" :
		    System.out.println("5. LIST MY PROJECTS");
			System.out.println("7. UPDATE MY TASK STATUS");
			System.out.println("9. VIEW MY PROJECT TASK");
			System.out.println("10. VIEW MY TASK");
			break;
			
			default: 
				System.out.println("Invalid Option!");
		}
		    }
		    System.out.println("0. EXIT");
	        System.out.println("ENTER OPTION: \n");
	}
	
    private void createUser() {
		System.out.println("Name: ");
		String name = sc.nextLine();
			
		System.out.println("Email: ");
		String email = sc.nextLine();
			
		System.out.println("Password: ");
		String pass = sc.nextLine();
			
		System.out.println("Role (ADMIN?USER) : ");
		String role = sc.nextLine();
			
		User u = new User();
		u.setName(name);
		u.setEmail(email);
		u.setPassword(pass);
		u.setRole(role);	
		userService.createUser(currentUser, u);
	}
    
	
    private void createProject() {
        System.out.println("\nProject Name: ");
        String name = sc.nextLine();

        System.out.println("Description: ");
        String desc = sc.nextLine();

        System.out.println("Status: ");
        String status = sc.nextLine();

        int ownerUserId = currentUser.getUserId();  // default to self
        System.out.print("Do you want to set project owner now? (yes/no): ");
        String choice = sc.nextLine();

        if (choice.equalsIgnoreCase("yes")) {
            List<User> allowedUsers = currentUser.getIsGlobalAdmin() ?
                    userService.listAllUsers(currentUser) : userService.getUserCreatedBy(currentUser);
            if (allowedUsers == null || allowedUsers.isEmpty()) {
                System.out.println("No users available to set as owner.");
            } else {
                System.out.println("Select owner:");
                for (int i = 0; i < allowedUsers.size(); i++) {
                    User u = allowedUsers.get(i);
                    System.out.println((i + 1) + ". " + u.getName() + " (" + u.getEmail() + ")");
                }
                System.out.print("Enter choice number: ");
                try {
                    int ch = Integer.parseInt(sc.nextLine());
                    if (ch >= 1 && ch <= allowedUsers.size()) {
                        ownerUserId = allowedUsers.get(ch - 1).getUserId();
                    } else {
                        System.out.println("Invalid selection. Defaulting to yourself.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input. Defaulting to yourself.");
                }
            }
        }
        Project p = new Project();
        p.setProjectName(name);
        p.setDescription(desc);
        p.setStatus(status);
        p.setUserId(ownerUserId);
        p.setCreatedBy(currentUser.getUserId());

        projectService.addProject(p);  
    }

	
	private void assignUser() {
		
	    List<Project> allowedProjects = projectService.listAllProjects(currentUser);
	    if (allowedProjects == null || allowedProjects.isEmpty()) {
	        System.out.println("No projects available to assign.");
	        return;
	    }
	    System.out.println("\nSelect Project:");
	    for (int i = 0; i < allowedProjects.size(); i++) {
	        Project p = allowedProjects.get(i);
	        System.out.println((i+1) + ". " + p.getProjectName());
	    }
	    System.out.print("Enter project choice number: ");
	    int pChoice;
	    try {
	        pChoice = Integer.parseInt(sc.nextLine());
	        if (pChoice < 1 || pChoice > allowedProjects.size()) {
	            System.out.println("Invalid project choice.");
	            return;
	        }
	    } 
	    catch (NumberFormatException ex) {
	        System.out.println("Invalid input.");
	        return;
	    }
	    Project selectedProject = allowedProjects.get(pChoice-1);
	    
	    List<User> allowedUsers;
	    if(currentUser.getIsGlobalAdmin()) {
	    	allowedUsers = userService.listAllUsers(currentUser);
	    }
	    else {
	        allowedUsers = userService.getUserCreatedBy(currentUser);
	        allowedUsers = (allowedUsers == null) ? new ArrayList<>() : allowedUsers;
		    allowedUsers.add(currentUser);
	    }
	    System.out.println("Select user to assign.");
	    for(int i = 0; i < allowedUsers.size(); i++) {
	    	User u = allowedUsers.get(i);
	    	System.out.println((i+1) + ". " + u.getName() + "(" + u.getEmail() + ")");
	    }
	    System.out.print("Enter user choice number: ");
	    int userChoice;
	    try {
	        userChoice = Integer.parseInt(sc.nextLine());
	        if (userChoice < 1 || userChoice > allowedUsers.size()) {
	            System.out.println("Invalid user choice.");
	            return;
	        }
	    } catch (NumberFormatException ex) {
	        System.out.println("Invalid input.");
	        return;
	    }
	    User selectedUser = allowedUsers.get(userChoice-1);
	    
	    System.out.print("Enter Role in Project (PROJECT_ADMIN, MEMBER): ");
	    String roleInProj = sc.nextLine().trim().toUpperCase()	;
	    if (roleInProj == null || roleInProj.trim().isEmpty()) {
	        System.out.println("Role in project cannot be empty.");
	        return;
	    }
		
		ProjectUser pu = new ProjectUser();
		pu.setProjectId(selectedProject.getProjectId());
		pu.setUserId(selectedUser.getUserId());
		pu.setRoleInProject(roleInProj);
		
		projectUserService.assignUserToProject(currentUser, pu);
	}
	
	
	private void listUsersByProject() {
		
		if(!currentUser.getRole().equalsIgnoreCase("ADMIN")){
	        System.out.println("Access denied: only ADMIN can view users in projects");
	        return;
	    }
		 List<Project> allowedProjects = projectService.listAllProjects(currentUser);
		    if (allowedProjects == null || allowedProjects.isEmpty()) {
		        System.out.println("No projects available.");
		        return;
		    }
		    
		    System.out.println("\nSelect Project to view users:");
		    for (int i = 0; i < allowedProjects.size(); i++) {
		        Project p = allowedProjects.get(i);
		        System.out.println((i+1) + ". " + p.getProjectName());
		    }
		    System.out.print("Enter project choice number: ");
		    int projChoice;
		    try {
		        projChoice = Integer.parseInt(sc.nextLine());
		        if (projChoice < 1 || projChoice > allowedProjects.size()) {
		            System.out.println("Invalid project choice.");
		            return;
		        }
		    } 
		    catch (NumberFormatException ex) {
		        System.out.println("Invalid input.");
		        return;
		    }
		    Project sel = allowedProjects.get(projChoice-1);
		    
		    List<ProjectUser> assigned = projectUserDAO.getUsersByProject(sel.getProjectId());
		    if (assigned == null || assigned.isEmpty()) {
		        System.out.println("No users assigned to this project.");
		        return;
		    }
		    
		    System.out.println("\nUsers in project '" + sel.getProjectName() + "':");
		    for (ProjectUser pu : assigned) {
		        User u = userDao.getUserById(pu.getUserId());
		        if (u != null) {
		            System.out.println("-- " + u.getName() + " (" + u.getEmail() + ") - Role in Project: " + pu.getRoleInProject());
		        } else {
		            System.out.println("- userId: " + pu.getUserId() + " - role: " + pu.getRoleInProject());
		        }
		    }
	}
	
	
	private void listProjectsByUser() {
	    if (!"GLOBAL_ADMIN".equalsIgnoreCase(currentUser.getRole()) && !"ADMIN".equalsIgnoreCase(currentUser.getRole())) {
	        List<Project> myProjects = projectService.listAllProjects(currentUser); 
	        if (myProjects == null || myProjects.isEmpty()) {
	            System.out.println("You have no projects.");
	            return;
	        }
	        System.out.println("\nYour Projects:");
	        for (Project p : myProjects) {
	            System.out.println("-- " + p.getProjectName());
	        }
	        return;
	    }
	    
	    List<User> possibleUsers;
	    if(currentUser.getIsGlobalAdmin()) {
	    	possibleUsers = userService.listAllUsers(currentUser);
	    }
	    else {
	    	possibleUsers = userService.getUserCreatedBy(currentUser);
	    }
	    if(possibleUsers == null || possibleUsers.isEmpty()) {
	    	System.out.println("No users available.");
	    	return;
	    }
	    
	    System.out.println("\nSelect User to view Projects.");
	    for (int i = 0; i < possibleUsers.size(); i++) {
	        User u = possibleUsers.get(i);
	        System.out.println((i+1) + ". " + u.getName() + " (" + u.getEmail() + ")");
	    }
	    System.out.print("Enter choice: ");
	    int userChoice;
	    try {
	        userChoice = Integer.parseInt(sc.nextLine());
	        if (userChoice < 1 || userChoice > possibleUsers.size()) {
	            System.out.println("Invalid choice.");
	            return;
	        }
	    }
	    catch(NumberFormatException e) {
	    	System.out.println("Invalid input.");
	    	return;
	    }
	    User chosen = possibleUsers.get(userChoice-1);
	    
	    List<ProjectUser> assigned = projectUserDAO.getProjectByUsers(chosen.getUserId());
	    if (assigned == null || assigned.isEmpty()) {
	        System.out.println("This user is not part of any projects.");
	        return;
	    }
	    
	    System.out.println("\nProjects for " + chosen.getName() + ":");
	    for (ProjectUser pu : assigned) {
	        Project p = projectService.findProjectById(pu.getProjectId());
	        if (p != null) {
	            System.out.println(p.getProjectName());
	        } else {
	            System.out.println("projectId: " + pu.getProjectId());
	        }
	    }
	}	
	
	private void deleteProject() {
		System.out.println("Project Name: ");
		String projname = sc.nextLine();
		Project p =projectDao.getProjectByName(projname);
		if(p == null){
		    System.out.println("Project not found!");
		    return;
		}
		System.out.println("User Email: ");
		String email = sc.nextLine();
		User u = userDao.getUserByEmail(email);
		if(u == null) {
			System.out.println("Email not found!");
			return;
		}
		projectUserService.removeUser(u, p.getProjectId(), u.getUserId());
	}
	
	private void createTask() {
		
		List<Project> projects = projectService.listAllProjects(currentUser);
	    if (projects.isEmpty()) {
	        System.out.println("No projects available.");
	        return;
	    }


	    System.out.println("\nSelect Project for Task:");
	    for (int i = 0; i < projects.size(); i++) {
	        Project p = projects.get(i);
	        System.out.println((i+1) + ". " + p.getProjectName());
	    }
	    
	    System.out.print("Project choice: ");
	    int projChoice;
	    try {
	        projChoice = Integer.parseInt(sc.nextLine());
	        if (projChoice < 1 || projChoice > projects.size()) {
	            System.out.println("Invalid choice.");
	            return;
	        }
	    }
	    catch(NumberFormatException e) {
	    	System.out.println("Invalid input");
	    	return;
	    }
	    Project selProject = projects.get(projChoice-1);
	    
	    List<ProjectUser> assigned = projectUserDAO.getUsersByProject(selProject.getProjectId());
	    if (assigned == null || assigned.isEmpty()) {
	        System.out.println("No users assigned to this project. Assign someone first.");
	        return;
	    }
	    List<User> possibleAssignees = new ArrayList<>();
	    for (ProjectUser pu : assigned) {
	        User u = userService.findUser(currentUser, pu.getUserId());
	        if (u != null) possibleAssignees.add(u);
	    }
	    if (possibleAssignees.isEmpty()) {
	        System.out.println("No visible assignees available for you.");
	        return;
	    }
	    
	    System.out.println("\nSelect User to assign task:");
	    for (int i = 0; i < possibleAssignees.size(); i++) {
	        User u = possibleAssignees.get(i);
	        System.out.println((i+1) + ". " + u.getName() + " (" + u.getEmail() + ")");
	    }
	    System.out.print("Assignee choice: ");
	    int aChoice;
	    try {
	        aChoice = Integer.parseInt(sc.nextLine());
	        if (aChoice < 1 || aChoice > possibleAssignees.size()) {
	            System.out.println("Invalid choice.");
	            return;
	        }
	    } catch (NumberFormatException ex) {
	        System.out.println("Invalid input.");
	        return;
	    }
	    User assignee = possibleAssignees.get(aChoice-1);

		System.out.println("Task Title: ");
		String title = sc.nextLine();
		System.out.println("Description: ");
		String desc = sc.nextLine();
		System.out.println("Status (TODO/IN_PROGRESS/DONE): ");
		String status = sc.nextLine();
		System.out.println("Enter start date (yyyy-mm-dd): ");
		LocalDate startDate = LocalDate.parse(sc.nextLine());

		System.out.println("Enter due date (yyyy-mm-dd): ");
		LocalDate dueDate = LocalDate.parse(sc.nextLine());

		if(dueDate.isBefore(startDate)) {
		    System.out.println("Due date cannot be before start date.");
		    return;
		}
		
		Task t = new Task();
		t.setTaskTitle(title);
		t.setTaskDescription(desc);
		t.setTaskStatus(status);
		t.setProjectId(selProject.getProjectId());
		t.setAssignedUserId(assignee.getUserId());
		t.setStartDate(startDate);
		t.setDueDate(dueDate);
		taskService.createTask(currentUser, t);	
	}
	
    private void updateTask() {
    	List<Task> tasks = taskService.listTasksByUser(currentUser);
    	if(tasks.isEmpty()) {
            System.out.println("No tasks available to update.");
            return;
        }
    	System.out.println("\nAvailable tasks:");
    	for (int i = 0; i < tasks.size(); i++) {
    	    System.out.println((i+1) + ". " + tasks.get(i).getTaskTitle() + " (Status: " + tasks.get(i).getTaskStatus() + ")");
    	}
        System.out.print("\nSelect task number to update: ");
        int taskChoice;
        try {
            taskChoice = Integer.parseInt(sc.nextLine());
            if (taskChoice < 1 || taskChoice > tasks.size()) {
                System.out.println("Invalid selection.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
            return;
        }
        
        Task selectedTask = tasks.get(taskChoice - 1);
        System.out.print("New Status (TODO/IN_PROGRESS/DONE): ");
        String status = sc.nextLine();
        
        Integer newAssigneeId = null;
        if ("ADMIN".equalsIgnoreCase(currentUser.getRole())) {
            List<ProjectUser> projectUsers = projectUserDAO.getUsersByProject(selectedTask.getProjectId());
            if (projectUsers != null && !projectUsers.isEmpty()) {
                System.out.println("\nSelect new assignee/Click enter to keep current):");
                for (int i = 0; i < projectUsers.size(); i++) {
                    User u = userDao.getUserById(projectUsers.get(i).getUserId());
                    System.out.println((i + 1) + ". " + u.getName() + " (" + u.getEmail() + ")");
                }
                String input = sc.nextLine();
                if (!input.isEmpty()) {
                    try {
                        int choice = Integer.parseInt(input);
                        if (choice >= 1 || choice <= projectUsers.size()) {
                        	newAssigneeId = projectUsers.get(choice - 1).getUserId();
                        } 
                        else {
                        	System.out.println("Invalid selection..");
                        }
                    } 
                    catch (NumberFormatException e) {
                        System.out.println("Invalid input.");
                    }
                }
            }
        }
        taskService.updateTask(currentUser, selectedTask.getTaskId(), status, newAssigneeId);
    }
    
    private void deleteTask() {
    	List<Task> tasks = taskService.listTasksByUser(currentUser);
    	    if (tasks.isEmpty()) {
    	        System.out.println("No tasks available to delete.");
    	        return;
    	}
    	System.out.println("\nAvailable tasks:");
    	    for (int i = 0; i < tasks.size(); i++) {
    	        System.out.println((i + 1) + ". " + tasks.get(i).getTaskTitle() +" (Status: " + tasks.get(i).getTaskStatus() + ")");
    	}
    	System.out.print("\nSelect task number to delete: ");
    	int choice;
        try {
    	    choice = Integer.parseInt(sc.nextLine());
    	    if (choice < 1 || choice > tasks.size()) {
    	        System.out.println("Invalid selection.");
    	        return;
    	    }
    	} 
        catch (NumberFormatException e) {
    	    System.out.println("Invalid input.");
    	    return;
    	}
        Task taskToDelete = tasks.get(choice - 1);
        taskService.deleteTask(currentUser, taskToDelete.getTaskId());
    }

    private void listTasksByProject() {
    	List<Project> allowedProjects = projectService.listAllProjects(currentUser);
        if (allowedProjects == null || allowedProjects.isEmpty()) {
            System.out.println("No projects available.");
            return;
        }
        System.out.println("\nSelect Project to view tasks:");
        for (int i = 0; i < allowedProjects.size(); i++) {
            Project p = allowedProjects.get(i);
            System.out.println((i+1) + ". " + p.getProjectName());
        }
        System.out.print("Enter choice: ");
        int choice;
        try {
            choice = Integer.parseInt(sc.nextLine());
            if (choice < 1 || choice > allowedProjects.size()) {
                System.out.println("Invalid choice.");
                return;
            }
        } 
        catch (NumberFormatException ex) {
            System.out.println("Invalid input.");
            return;
        }
        Project selProject = allowedProjects.get(choice - 1);
        taskService.listTasksByProject(currentUser, selProject.getProjectId());
    }

    private void listTasksByUser() {
    	List<Task> tasks = taskService.listTasksByUser(currentUser);
    	  if (tasks.isEmpty()) {
    	        System.out.println("No tasks available for you.");
    	        return;
    	  }
    	  System.out.println("\nYour Tasks:");
    	  for (int i = 0; i < tasks.size(); i++) {
    	      Task t = tasks.get(i);
    	      System.out.println((i+1) + ". " + t.getTaskTitle() + " (Status: " + t.getTaskStatus() + ")");
    	    }
    }
    
    private void deleteUser() {

        List<User> deletableUsers;
        if (currentUser.getIsGlobalAdmin()) {
            deletableUsers = userService.listAllUsers(currentUser);
        } else {
            deletableUsers = userService.getUserCreatedBy(currentUser);
        }
        List<User> filteredUsers = new ArrayList<>();
        for (User u : deletableUsers) {
        	if (u.getUserId() != currentUser.getUserId()) {
                filteredUsers.add(u);
            }
        }
        deletableUsers = filteredUsers;


        if (deletableUsers == null || deletableUsers.isEmpty()) {
            System.out.println("No users available to delete.");
            return;
        }

        System.out.println("\nSelect a user to delete:");
        for (int i = 0; i < deletableUsers.size(); i++) {
            User u = deletableUsers.get(i);
            System.out.println((i+1) + ". " + u.getName() + " (" + u.getEmail() + ") - Role: " + u.getRole());
        }

        System.out.print("Enter choice number: ");
        int choice;
        try {
            choice = Integer.parseInt(sc.nextLine());
            if (choice < 1 || choice > deletableUsers.size()) {
                System.out.println("Invalid choice.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
            return;
        }

        User selectedUser = deletableUsers.get(choice - 1);
        userService.deleteUsers(currentUser, selectedUser.getUserId());
    }

    
}

