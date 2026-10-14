import { Application, ApplicationStatus, RecruiterDashboard, StudentDashboard } from '../types';
import { request } from './api';

export const applicationService = {
  async applyForJob(jobId: number): Promise<Application> {
    return request<Application>(`/applications/jobs/${jobId}`, {
      method: 'POST',
    });
  },

  async getMyApplications(): Promise<Application[]> {
    return request<Application[]>('/applications/my');
  },

  async getJobApplicants(jobId: number): Promise<Application[]> {
    return request<Application[]>(`/applications/jobs/${jobId}/applicants`);
  },

  async getAllRecruiterApplications(): Promise<Application[]> {
    return request<Application[]>('/applications/recruiter');
  },

  async updateStatus(applicationId: number, status: ApplicationStatus): Promise<{ message: string; status: string }> {
    return request<{ message: string; status: string }>(`/applications/${applicationId}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ status }),
    });
  },

  async getStudentDashboard(): Promise<StudentDashboard> {
    return request<StudentDashboard>('/student/dashboard');
  },

  async getRecruiterDashboard(): Promise<RecruiterDashboard> {
    return request<RecruiterDashboard>('/recruiter/dashboard');
  },
};
