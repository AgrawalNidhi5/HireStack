import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { RecruiterDashboard, ApplicationStatus } from '../types';
import { applicationService } from '../services/applicationService';
import { StatusBadge } from '../components/StatusBadge';
import { useAuth } from '../context/AuthContext';
import {
  Briefcase,
  Users,
  CheckCircle2,
  Clock,
  PlusCircle,
  TrendingUp,
  Award,
  XCircle,
  ArrowRight,
  RefreshCw,
  Building2,
  Calendar,
  Sparkles,
} from 'lucide-react';

export const RecruiterDashboardPage: React.FC = () => {
  const { user } = useAuth();
  const navigate = useNavigate();

  const [dashboard, setDashboard] = useState<RecruiterDashboard | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  const fetchDashboard = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await applicationService.getRecruiterDashboard();
      setDashboard(data);
    } catch (err: any) {
      setError(err.message || 'Failed to load recruiter dashboard');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDashboard();
  }, []);

  if (loading) {
    return (
      <div className="max-w-7xl mx-auto px-4 py-12 flex items-center justify-center min-h-[50vh]">
        <div className="flex flex-col items-center gap-3">
          <div className="w-8 h-8 border-3 border-indigo-600 border-t-transparent rounded-full animate-spin"></div>
          <p className="text-sm text-slate-500 font-medium">Loading recruiter console...</p>
        </div>
      </div>
    );
  }

  if (error || !dashboard) {
    return (
      <div className="max-w-7xl mx-auto px-4 py-12">
        <div className="bg-rose-50 border border-rose-200 rounded-2xl p-6 text-center space-y-3">
          <p className="text-rose-700 font-medium">{error || 'Could not load recruiter dashboard'}</p>
          <button
            onClick={fetchDashboard}
            className="px-4 py-2 bg-rose-600 text-white rounded-lg text-sm font-semibold hover:bg-rose-700"
          >
            Retry
          </button>
        </div>
      </div>
    );
  }

  const statusMap = dashboard.applicationsByStatus || {};

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Welcome Banner */}
      <div className="bg-white rounded-2xl border border-slate-200/80 p-6 sm:p-8 flex flex-col sm:flex-row items-start sm:items-center justify-between gap-6 shadow-xs">
        <div className="space-y-1">
          <div className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full bg-indigo-50 border border-indigo-100 text-indigo-700 text-xs font-semibold">
            <Sparkles className="w-3.5 h-3.5" />
            <span>Recruiter Console</span>
          </div>
          <h1 className="text-2xl sm:text-3xl font-extrabold text-slate-900 tracking-tight">
            Welcome, {dashboard.name}!
          </h1>
          <p className="text-sm text-slate-500">
            {dashboard.email} • Manage your job requisitions and candidate hiring pipeline.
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
            to="/recruiter/jobs/new"
            className="px-4 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold text-sm rounded-xl shadow-xs transition-all flex items-center gap-2"
          >
            <PlusCircle className="w-4 h-4" />
            <span>Create New Job</span>
          </Link>
        </div>
      </div>

      {/* High-Level Stat Counters */}
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-5">
        <div className="bg-white p-6 rounded-2xl border border-slate-200/80 shadow-xs flex items-center justify-between">
          <div>
            <p className="text-xs font-semibold text-slate-500 uppercase tracking-wider">Total Positions Posted</p>
            <p className="text-3xl font-extrabold text-slate-900 mt-2">{dashboard.totalJobsPosted}</p>
            <p className="text-xs text-slate-400 mt-1">{dashboard.activeJobs} currently active</p>
          </div>
          <div className="w-12 h-12 rounded-xl bg-indigo-50 text-indigo-600 flex items-center justify-center">
            <Briefcase className="w-6 h-6" />
          </div>
        </div>

        <div className="bg-white p-6 rounded-2xl border border-slate-200/80 shadow-xs flex items-center justify-between">
          <div>
            <p className="text-xs font-semibold text-slate-500 uppercase tracking-wider">Total Candidate Submissions</p>
            <p className="text-3xl font-extrabold text-slate-900 mt-2">{dashboard.totalApplicants}</p>
            <p className="text-xs text-slate-400 mt-1">Across all your open jobs</p>
          </div>
          <div className="w-12 h-12 rounded-xl bg-purple-50 text-purple-600 flex items-center justify-center">
            <Users className="w-6 h-6" />
          </div>
        </div>

        <div className="bg-white p-6 rounded-2xl border border-slate-200/80 shadow-xs flex items-center justify-between">
          <div>
            <p className="text-xs font-semibold text-slate-500 uppercase tracking-wider">Shortlisted Candidates</p>
            <p className="text-3xl font-extrabold text-amber-600 mt-2">
              {(statusMap['SHORTLISTED'] || 0) + (statusMap['INTERVIEW'] || 0)}
            </p>
            <p className="text-xs text-slate-400 mt-1">In review or interview stages</p>
          </div>
          <div className="w-12 h-12 rounded-xl bg-amber-50 text-amber-600 flex items-center justify-center">
            <TrendingUp className="w-6 h-6" />
          </div>
        </div>
      </div>

      {/* Recruitment Funnel Breakdown */}
      <div className="bg-white rounded-2xl border border-slate-200/80 p-6 shadow-xs space-y-4">
        <h2 className="text-base font-bold text-slate-900">Applicant Pipeline Distribution</h2>
        <div className="grid grid-cols-2 sm:grid-cols-5 gap-3">
          <div className="p-4 rounded-xl bg-blue-50/60 border border-blue-100 text-center">
            <p className="text-xs font-semibold text-blue-700">APPLIED</p>
            <p className="text-2xl font-bold text-blue-900 mt-1">{statusMap['APPLIED'] || 0}</p>
            <p className="text-[11px] text-blue-600 mt-0.5">New Submissions</p>
          </div>

          <div className="p-4 rounded-xl bg-amber-50/60 border border-amber-100 text-center">
            <p className="text-xs font-semibold text-amber-700">SHORTLISTED</p>
            <p className="text-2xl font-bold text-amber-900 mt-1">{statusMap['SHORTLISTED'] || 0}</p>
            <p className="text-[11px] text-amber-600 mt-0.5">Under Review</p>
          </div>

          <div className="p-4 rounded-xl bg-purple-50/60 border border-purple-100 text-center">
            <p className="text-xs font-semibold text-purple-700">INTERVIEW</p>
            <p className="text-2xl font-bold text-purple-900 mt-1">{statusMap['INTERVIEW'] || 0}</p>
            <p className="text-[11px] text-purple-600 mt-0.5">Tech Round</p>
          </div>

          <div className="p-4 rounded-xl bg-emerald-50/60 border border-emerald-100 text-center">
            <p className="text-xs font-semibold text-emerald-700">SELECTED</p>
            <p className="text-2xl font-bold text-emerald-900 mt-1">{statusMap['SELECTED'] || 0}</p>
            <p className="text-[11px] text-emerald-600 mt-0.5">Offers Extended</p>
          </div>

          <div className="p-4 rounded-xl bg-rose-50/60 border border-rose-100 text-center">
            <p className="text-xs font-semibold text-rose-700">REJECTED</p>
            <p className="text-2xl font-bold text-rose-900 mt-1">{statusMap['REJECTED'] || 0}</p>
            <p className="text-[11px] text-rose-600 mt-0.5">Not Selected</p>
          </div>
        </div>
      </div>

      {/* Two columns: Recent Applicants and Active Jobs */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
        {/* Recent Applicants */}
        <div className="space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="text-lg font-bold text-slate-900">Recent Applicants</h2>
            <Link
              to="/recruiter/applicants"
              className="text-xs font-semibold text-indigo-600 hover:text-indigo-700 flex items-center gap-1"
            >
              Manage all ({dashboard.totalApplicants})
              <ArrowRight className="w-3.5 h-3.5" />
            </Link>
          </div>

          <div className="bg-white rounded-2xl border border-slate-200/80 overflow-hidden shadow-xs">
            {dashboard.recentApplications.length === 0 ? (
              <div className="p-8 text-center text-slate-500 text-sm">
                No candidate applications received yet.
              </div>
            ) : (
              <div className="divide-y divide-slate-100">
                {dashboard.recentApplications.map((app) => (
                  <div key={app.id} className="p-4 flex items-center justify-between gap-4">
                    <div>
                      <p className="font-semibold text-slate-900 text-sm">{app.studentName}</p>
                      <p className="text-xs text-slate-500">{app.studentEmail} • Applied for {app.jobTitle}</p>
                    </div>
                    <StatusBadge status={app.status} size="sm" />
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>

        {/* Recently Posted Jobs */}
        <div className="space-y-4">
          <div className="flex items-center justify-between">
            <h2 className="text-lg font-bold text-slate-900">Your Posted Jobs</h2>
            <Link
              to="/recruiter/jobs"
              className="text-xs font-semibold text-indigo-600 hover:text-indigo-700 flex items-center gap-1"
            >
              Manage all ({dashboard.totalJobsPosted})
              <ArrowRight className="w-3.5 h-3.5" />
            </Link>
          </div>

          <div className="bg-white rounded-2xl border border-slate-200/80 overflow-hidden shadow-xs">
            {dashboard.recentJobs.length === 0 ? (
              <div className="p-8 text-center space-y-2">
                <p className="text-sm text-slate-500">You haven't posted any jobs yet.</p>
                <Link
                  to="/recruiter/jobs/new"
                  className="inline-block px-3.5 py-1.5 bg-indigo-600 text-white rounded-lg text-xs font-semibold"
                >
                  Create Your First Job
                </Link>
              </div>
            ) : (
              <div className="divide-y divide-slate-100">
                {dashboard.recentJobs.map((job) => (
                  <div key={job.id} className="p-4 flex items-center justify-between gap-4">
                    <div>
                      <h4 className="font-semibold text-slate-900 text-sm">{job.title}</h4>
                      <p className="text-xs text-slate-500">{job.location} • {job.jobType}</p>
                    </div>
                    <span
                      className={`text-xs px-2.5 py-1 rounded-full font-medium ${
                        job.active
                          ? 'bg-emerald-50 text-emerald-700 border border-emerald-200'
                          : 'bg-slate-100 text-slate-500 border border-slate-200'
                      }`}
                    >
                      {job.active ? 'Active' : 'Closed'}
                    </span>
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};
