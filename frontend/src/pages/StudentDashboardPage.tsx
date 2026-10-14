import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { StudentDashboard, Job } from '../types';
import { applicationService } from '../services/applicationService';
import { StatusBadge } from '../components/StatusBadge';
import { JobCard } from '../components/JobCard';
import { Modal } from '../components/Modal';
import { useAuth } from '../context/AuthContext';
import {
  FileText,
  Clock,
  Award,
  CheckCircle,
  XCircle,
  Briefcase,
  ArrowRight,
  TrendingUp,
  Building2,
  Calendar,
  Sparkles,
  RefreshCw,
} from 'lucide-react';

export const StudentDashboardPage: React.FC = () => {
  const { user } = useAuth();
  const navigate = useNavigate();

  const [dashboard, setDashboard] = useState<StudentDashboard | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [selectedJob, setSelectedJob] = useState<Job | null>(null);
  const [applyingJobId, setApplyingJobId] = useState<number | null>(null);
  const [actionSuccess, setActionSuccess] = useState<string | null>(null);

  const fetchDashboard = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await applicationService.getStudentDashboard();
      setDashboard(data);
    } catch (err: any) {
      setError(err.message || 'Failed to load dashboard');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDashboard();
  }, []);

  const handleApply = async (job: Job) => {
    setApplyingJobId(job.id);
    setActionSuccess(null);
    try {
      await applicationService.applyForJob(job.id);
      setActionSuccess(`Successfully applied for ${job.title} at ${job.company}!`);
      // Refresh dashboard to reflect new application
      await fetchDashboard();
    } catch (err: any) {
      alert(err.message || 'Application failed');
    } finally {
      setApplyingJobId(null);
    }
  };

  if (loading) {
    return (
      <div className="max-w-7xl mx-auto px-4 py-12 flex items-center justify-center min-h-[50vh]">
        <div className="flex flex-col items-center gap-3">
          <div className="w-8 h-8 border-3 border-indigo-600 border-t-transparent rounded-full animate-spin"></div>
          <p className="text-sm text-slate-500 font-medium">Loading your student dashboard...</p>
        </div>
      </div>
    );
  }

  if (error || !dashboard) {
    return (
      <div className="max-w-7xl mx-auto px-4 py-12">
        <div className="bg-rose-50 border border-rose-200 rounded-2xl p-6 text-center space-y-3">
          <p className="text-rose-700 font-medium">{error || 'Could not load student dashboard'}</p>
          <button
            onClick={fetchDashboard}
            className="px-4 py-2 bg-rose-600 text-white rounded-lg text-sm font-semibold hover:bg-rose-700"
          >
            Try Again
          </button>
        </div>
      </div>
    );
  }

  const appliedJobIds = new Set(dashboard.recentApplications.map((a) => a.jobId));

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Welcome & Profile Header */}
      <div className="bg-white rounded-2xl border border-slate-200/80 p-6 sm:p-8 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-6 shadow-xs">
        <div className="space-y-1">
          <div className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-indigo-50 border border-indigo-100 text-indigo-700 text-xs font-semibold">
            <Sparkles className="w-3.5 h-3.5" />
            <span>Candidate Portal</span>
          </div>
          <h1 className="text-2xl sm:text-3xl font-extrabold text-slate-900 tracking-tight">
            Welcome back, {dashboard.name}!
          </h1>
          <p className="text-sm text-slate-500">
            {dashboard.email} • Track your application statuses and discover new campus hiring drives.
          </p>
        </div>

        <div className="flex items-center gap-3">
          <button
            onClick={fetchDashboard}
            className="p-2.5 rounded-xl border border-slate-200 text-slate-600 hover:bg-slate-50 transition-colors"
            title="Refresh dashboard"
          >
            <RefreshCw className="w-4 h-4" />
          </button>
          <Link
            to="/jobs"
            className="px-4 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold text-sm rounded-xl shadow-xs transition-all flex items-center gap-2"
          >
            <Briefcase className="w-4 h-4" />
            <span>Explore Jobs</span>
          </Link>
        </div>
      </div>

      {actionSuccess && (
        <div className="p-4 bg-emerald-50 border border-emerald-200 text-emerald-800 rounded-xl text-sm font-medium flex items-center justify-between">
          <span>{actionSuccess}</span>
          <button onClick={() => setActionSuccess(null)} className="text-emerald-600 text-xs font-bold">✕</button>
        </div>
      )}

      {/* Metrics Grid */}
      <div className="grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-6 gap-3.5">
        <div className="bg-white p-4 rounded-xl border border-slate-200/80 shadow-xs space-y-1">
          <div className="flex items-center justify-between text-slate-500 text-xs font-medium">
            <span>Total</span>
            <FileText className="w-4 h-4 text-slate-400" />
          </div>
          <p className="text-2xl font-bold text-slate-900">{dashboard.totalApplications}</p>
          <p className="text-[11px] text-slate-400">Applications</p>
        </div>

        <div className="bg-white p-4 rounded-xl border border-slate-200/80 shadow-xs space-y-1">
          <div className="flex items-center justify-between text-blue-600 text-xs font-medium">
            <span>Pending</span>
            <Clock className="w-4 h-4 text-blue-500" />
          </div>
          <p className="text-2xl font-bold text-blue-700">{dashboard.pendingApplications}</p>
          <p className="text-[11px] text-slate-400">Applied state</p>
        </div>

        <div className="bg-white p-4 rounded-xl border border-slate-200/80 shadow-xs space-y-1">
          <div className="flex items-center justify-between text-amber-600 text-xs font-medium">
            <span>Shortlisted</span>
            <TrendingUp className="w-4 h-4 text-amber-500" />
          </div>
          <p className="text-2xl font-bold text-amber-700">{dashboard.shortlistedApplications}</p>
          <p className="text-[11px] text-slate-400">For review</p>
        </div>

        <div className="bg-white p-4 rounded-xl border border-slate-200/80 shadow-xs space-y-1">
          <div className="flex items-center justify-between text-purple-600 text-xs font-medium">
            <span>Interview</span>
            <Award className="w-4 h-4 text-purple-500" />
          </div>
          <p className="text-2xl font-bold text-purple-700">{dashboard.interviewApplications}</p>
          <p className="text-[11px] text-slate-400">Scheduled</p>
        </div>

        <div className="bg-white p-4 rounded-xl border border-slate-200/80 shadow-xs space-y-1">
          <div className="flex items-center justify-between text-emerald-600 text-xs font-medium">
            <span>Selected</span>
            <CheckCircle className="w-4 h-4 text-emerald-500" />
          </div>
          <p className="text-2xl font-bold text-emerald-700">{dashboard.selectedApplications}</p>
          <p className="text-[11px] text-slate-400">Offers made</p>
        </div>

        <div className="bg-white p-4 rounded-xl border border-slate-200/80 shadow-xs space-y-1">
          <div className="flex items-center justify-between text-rose-600 text-xs font-medium">
            <span>Rejected</span>
            <XCircle className="w-4 h-4 text-rose-500" />
          </div>
          <p className="text-2xl font-bold text-rose-700">{dashboard.rejectedApplications}</p>
          <p className="text-[11px] text-slate-400">Closed</p>
        </div>
      </div>

      {/* Main Content Grid: Recent Applications & Recent Jobs */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
        {/* Left Column: Recent Applications (2 cols) */}
        <div className="lg:col-span-2 space-y-4">
          <div className="flex items-center justify-between">
            <div>
              <h2 className="text-lg font-bold text-slate-900">Your Recent Applications</h2>
              <p className="text-xs text-slate-500">Live recruitment statuses for roles you applied to</p>
            </div>
            <Link
              to="/student/applications"
              className="text-xs font-semibold text-indigo-600 hover:text-indigo-700 flex items-center gap-1"
            >
              View all ({dashboard.totalApplications})
              <ArrowRight className="w-3.5 h-3.5" />
            </Link>
          </div>

          <div className="bg-white rounded-2xl border border-slate-200/80 overflow-hidden shadow-xs">
            {dashboard.recentApplications.length === 0 ? (
              <div className="p-8 text-center space-y-3">
                <FileText className="w-10 h-10 text-slate-300 mx-auto" />
                <p className="text-sm text-slate-600 font-medium">You haven't submitted any applications yet.</p>
                <Link
                  to="/jobs"
                  className="inline-flex items-center gap-1.5 px-4 py-2 bg-indigo-600 text-white text-xs font-semibold rounded-lg hover:bg-indigo-700"
                >
                  Find and Apply for Jobs
                </Link>
              </div>
            ) : (
              <div className="divide-y divide-slate-100">
                {dashboard.recentApplications.map((app) => (
                  <div
                    key={app.id}
                    className="p-4 sm:p-5 flex items-center justify-between gap-4 hover:bg-slate-50/50 transition-colors"
                  >
                    <div className="space-y-1">
                      <h4 className="font-semibold text-slate-900 text-sm">{app.jobTitle}</h4>
                      <div className="flex items-center gap-3 text-xs text-slate-500">
                        <span className="flex items-center gap-1 font-medium text-slate-700">
                          <Building2 className="w-3.5 h-3.5 text-slate-400" />
                          {app.company}
                        </span>
                        <span className="flex items-center gap-1">
                          <Calendar className="w-3.5 h-3.5 text-slate-400" />
                          {new Date(app.appliedAt).toLocaleDateString(undefined, {
                            month: 'short',
                            day: 'numeric',
                            year: 'numeric',
                          })}
                        </span>
                      </div>
                    </div>

                    <div>
                      <StatusBadge status={app.status} size="md" />
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>

        {/* Right Column: Recommended / Recent Jobs (1 col) */}
        <div className="space-y-4">
          <div className="flex items-center justify-between">
            <div>
              <h2 className="text-lg font-bold text-slate-900">New Openings</h2>
              <p className="text-xs text-slate-500">Fresh listings from tech recruiters</p>
            </div>
            <Link
              to="/jobs"
              className="text-xs font-semibold text-indigo-600 hover:text-indigo-700"
            >
              All Openings
            </Link>
          </div>

          <div className="space-y-3">
            {dashboard.recentJobs.slice(0, 3).map((job) => (
              <JobCard
                key={job.id}
                job={job}
                onViewDetails={(j) => setSelectedJob(j)}
                onApply={handleApply}
                hasApplied={appliedJobIds.has(job.id)}
                isStudent={true}
              />
            ))}
          </div>
        </div>
      </div>

      {/* Job Details Modal */}
      {selectedJob && (
        <Modal
          isOpen={!!selectedJob}
          onClose={() => setSelectedJob(null)}
          title={selectedJob.title}
        >
          <div className="space-y-4">
            <div className="flex items-center justify-between border-b border-slate-100 pb-3">
              <div>
                <p className="font-semibold text-slate-900 text-lg">{selectedJob.company}</p>
                <p className="text-xs text-slate-500">{selectedJob.location} • {selectedJob.jobType}</p>
              </div>
              {selectedJob.salary && (
                <p className="text-base font-bold text-emerald-600">{selectedJob.salary}</p>
              )}
            </div>

            <div>
              <h4 className="text-xs font-bold text-slate-900 uppercase tracking-wider mb-1.5">
                Role Description
              </h4>
              <p className="text-sm text-slate-600 leading-relaxed whitespace-pre-line">
                {selectedJob.description}
              </p>
            </div>

            <div>
              <h4 className="text-xs font-bold text-slate-900 uppercase tracking-wider mb-1.5">
                Required Skills
              </h4>
              <div className="flex flex-wrap gap-1.5">
                {selectedJob.skills.split(',').map((skill, idx) => (
                  <span
                    key={idx}
                    className="text-xs px-2.5 py-1 bg-slate-100 text-slate-700 rounded-md font-medium"
                  >
                    {skill.trim()}
                  </span>
                ))}
              </div>
            </div>

            <div className="pt-4 border-t border-slate-100 flex justify-end gap-3">
              <button
                onClick={() => setSelectedJob(null)}
                className="px-4 py-2 border border-slate-200 rounded-lg text-sm font-medium text-slate-600 hover:bg-slate-50"
              >
                Close
              </button>
              <button
                onClick={() => {
                  handleApply(selectedJob);
                  setSelectedJob(null);
                }}
                disabled={appliedJobIds.has(selectedJob.id) || applyingJobId === selectedJob.id}
                className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg text-sm font-semibold disabled:opacity-50"
              >
                {appliedJobIds.has(selectedJob.id) ? 'Already Applied' : 'Apply for this Role'}
              </button>
            </div>
          </div>
        </Modal>
      )}
    </div>
  );
};
