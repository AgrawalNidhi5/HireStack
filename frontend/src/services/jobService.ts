import { Job, JobRequest, PageResponse } from '../types';
import { request } from './api';

export const jobService = {
  async getJobs(params?: { keyword?: string; location?: string; jobType?: string }): Promise<Job[]> {
    const query = new URLSearchParams();
    if (params?.keyword) query.set('keyword', params.keyword);
    if (params?.location) query.set('location', params.location);
    if (params?.jobType) query.set('jobType', params.jobType);

    const qs = query.toString();
    const endpoint = `/jobs${qs ? `?${qs}` : ''}`;
    return request<Job[]>(endpoint);
  },

  async getPagedJobs(params?: {
    keyword?: string;
    location?: string;
    jobType?: string;
    page?: number;
    size?: number;
  }): Promise<PageResponse<Job>> {
    const query = new URLSearchParams();
    if (params?.keyword) query.set('keyword', params.keyword);
    if (params?.location) query.set('location', params.location);
    if (params?.jobType) query.set('jobType', params.jobType);
    if (params?.page !== undefined) query.set('page', params.page.toString());
    if (params?.size !== undefined) query.set('size', params.size.toString());

    const qs = query.toString();
    const endpoint = `/jobs${qs ? `?${qs}` : ''}`;
    return request<PageResponse<Job>>(endpoint);
  },

  async getJobById(id: number): Promise<Job> {
    return request<Job>(`/jobs/${id}`);
  },

  async createJob(data: JobRequest): Promise<Job> {
    return request<Job>('/recruiter/jobs', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  },

  async getRecruiterJobs(): Promise<Job[]> {
    return request<Job[]>('/recruiter/jobs');
  },

  async updateJob(id: number, data: JobRequest): Promise<Job> {
    return request<Job>(`/recruiter/jobs/${id}`, {
      method: 'PUT',
      body: JSON.stringify(data),
    });
  },

  async toggleJobStatus(id: number): Promise<Job> {
    return request<Job>(`/recruiter/jobs/${id}/toggle-status`, {
      method: 'PATCH',
    });
  },

  async deleteJob(id: number): Promise<{ message: string; id: string }> {
    return request<{ message: string; id: string }>(`/recruiter/jobs/${id}`, {
      method: 'DELETE',
    });
  },
};
