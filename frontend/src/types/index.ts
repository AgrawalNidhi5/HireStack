export type Role = 'STUDENT' | 'RECRUITER' | 'ADMIN';

export type ApplicationStatus = 'APPLIED' | 'SHORTLISTED' | 'INTERVIEW' | 'SELECTED' | 'REJECTED';

export interface User {
  id: number;
  name: string;
  email: string;
  role: Role;
}

export interface AuthResponse {
  message: string;
  userId?: number;
  name?: string;
  email: string;
  role: Role;
  token: string | null;
}

export interface Job {
  id: number;
  title: string;
  company: string;
  description: string;
  location: string;
  jobType: string;
  skills: string;
  salary?: string;
  active: boolean;
  createdAt: string;
  recruiterId?: number;
  recruiterName?: string;
  recruiterEmail?: string;
}

export interface JobRequest {
  title: string;
  company: string;
  description: string;
  location: string;
  jobType: string;
  skills: string;
  salary?: string;
  active?: boolean;
}

export interface Application {
  id: number;
  studentId: number;
  studentName: string;
  studentEmail: string;
  jobId: number;
  jobTitle: string;
  company: string;
  status: ApplicationStatus;
  appliedAt: string;
}

export interface StudentDashboard {
  name: string;
  email: string;
  totalApplications: number;
  pendingApplications: number;
  shortlistedApplications: number;
  interviewApplications: number;
  selectedApplications: number;
  rejectedApplications: number;
  recentApplications: Application[];
  recentJobs: Job[];
}

export interface RecruiterDashboard {
  name: string;
  email: string;
  totalJobsPosted: number;
  activeJobs: number;
  totalApplicants: number;
  applicationsByStatus: Record<string, number>;
  recentApplications: Application[];
  recentJobs: Job[];
}

export interface ApiError {
  timestamp?: string;
  status: number;
  error?: string;
  message: string;
  path?: string;
  validationErrors?: Record<string, string>;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
}

export interface UserProfile {
  id: number;
  name: string;
  email: string;
  role: Role;
  createdAt: string;
}
