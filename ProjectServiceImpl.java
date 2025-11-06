package serviceImpl;

import java.util.ArrayList;
import java.util.List;

import DAO.ProjectDAO;
import DAO.ProjectUserDAO;
import model.Project;
import model.ProjectUser;
import model.User;
import service.ProjectService;

public class ProjectServiceImpl implements ProjectService {
	
	private final ProjectDAO projectDao;
	private final ProjectUserDAO projectUserDao;
	
	public ProjectServiceImpl(ProjectDAO projectDao, ProjectUserDAO projectUserDao) {
		this.projectDao = projectDao;
		this.projectUserDao = projectUserDao;
	}

	@Override
	public boolean addProject(Project project) {
	    if (project.getProjectName() == null || project.getProjectName().isEmpty()) {
	        System.out.println("Project name cannot be empty");
	        return false;
	    }

	    boolean added = projectDao.addProject(project);
	    if (!added || project.getProjectId() <= 0) {
	        System.out.println("Error: project ID not generated.");
	        return false;
	    }

	    ProjectUser pu = new ProjectUser();
	    pu.setProjectId(project.getProjectId());  
	    pu.setUserId(project.getUserId());
	    pu.setRoleInProject("PROJECT_ADMIN");

	    if (!projectUserDao.assignUserToProject(pu)) {
	        System.out.println("Error assigning owner to project!");
	        return false;
	    }
	    System.out.println("Project added and owner assigned successfully!");
	    return true;
	}


	
	@Override
	public Project findProjectById(int projectId) {
		return projectDao.getProjectById(projectId);
	}

	
	@Override
	public void updateProject(Project project) {
		
		if(project.getProjectId() <= 0) {
			System.out.println("Invalid Project Id.");
			return;
		}

		boolean updated = projectDao.updateProject(project);
		if(updated) {
		System.out.println("Project updated successfully!");
		}else {
			System.out.println("Failed to update project.");
		}
	}

	
	@Override
	public void deleteProject(int projectId) {
		projectDao.deleteProject(projectId);
		System.out.println("Project deleted successfully!");
	}

	
	@Override
	public List<Project> listAllProjects(User requester) {

	    if (requester.getIsGlobalAdmin()) {
	        return projectDao.getAllProjects(requester);
	    }

	    if ("ADMIN".equalsIgnoreCase(requester.getRole())) {
	        return projectDao.getProjectsCreatedBy(requester.getUserId());
	    }

	    List<ProjectUser> assigned = projectUserDao.getProjectByUsers(requester.getUserId());
	    List<Project> projects = new ArrayList<>();

	    for (ProjectUser p : assigned) {
	        Project pr = projectDao.getProjectById(p.getProjectId());
	        if (pr != null) {
	            projects.add(pr);
	        }
	    }
	    return projects;
	}



	@Override
	public Project getProjectByName(String name) {
	    return projectDao.getProjectByName(name);
	}
}

