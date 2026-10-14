import React, { useEffect, useState } from 'react';
import { Job, Application } from '../types';
import { jobService } from '../services/jobService';
import { applicationService } from '../services/applicationService';
import { JobCard } from '../components/JobCard';
import { Modal } from '../components/Modal';
import { useAuth } from '../context/AuthContext';
import {
  Search,
  MapPin,
  Briefcase,
  Filter,
  X,
  AlertCircle,
  CheckCircle2,
  Building2,
  Calendar,
} from 'lucide-react';

export const JobDiscoveryPage: React.FC = () => {
  const { isAuthenticated, isStudent } = useAuth();

  const [jobs, setJobs] = useState<Job[]>([]);
  const [appliedJobIds, setAppliedJobIds] = useState<Set<number>>(new Set());
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  // Search and filter states
  const [keyword, setKeyword] = useState('');
  const [location, setLocation] = useState('');
  const [jobType, setJobType] = useState('');

  // Selected job for detail modal
  const [selectedJob, setSelectedJob] = useState<Job | null>(null);
  const [applyLoading, setApplyLoading] = useState(false);
  const [notification, setNotification] = useState<{ type: 'success' | 'error'; message: string } | null>(null);

  const fetchJobs = async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await jobService.getJobs({
        keyword: keyword || undefined,
        location: location || undefined,
        jobType: jobType || undefined,
      });
      setJobs(data);
    } catch (err: any) {
      setError(err.message || 'Failed to load jobs');
    } finally {
      setLoading(false);
    }
  };

  const fetchAppliedJobs = async () => {
    if (isAuthenticated && isStudent) {
      try {
        const apps = await applicationService.getMyApplications();
        setAppliedJobIds(new Set(apps.map((a) => a.jobId)));
      } catch (err) {
        console.error('Failed to fetch applied jobs', err);
      }
    }
  };

  useEffect(() => {
    fetchJobs();
    fetchAppliedJobs();
  }, [keyword, location, jobType]);

  const handleApply = async (job: Job) => {
    if (!isAuthenticated) {
      setNotification({
        type: 'error',
        message: 'Please sign in as a student to apply for jobs.',
      });
      return;
    }

    if (!isStudent) {
      setNotification({
        type: 'error',
        message: 'Only registered students can apply for jobs.',
      });
      return;
    }

    setApplyLoading(true);
    setNotification(null);

    try {
      await applicationService.applyForJob(job.id);
      setAppliedJobIds((prev) => new Set(prev).add(job.id));
      setNotification({
        type: 'success',
        message: `Application submitted successfully for "${job.title}" at ${job.company}!`,
      });
      if (selectedJob?.id === job.id) {
        setSelectedJob(null);
      }
    } catch (err: any) {
      setNotification({
        type: 'error',
        message: err.message || 'Failed to submit application',
      });
    } finally {
      setApplyLoading(false);
    }
  };

  const clearFilters = () => {
    setKeyword('');
    setLocation('');
    setJobType('');
  };

  const hasActiveFilters = Boolean(keyword || location || jobType);

  return (
    <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8 space-y-8">
      {/* Search Header */}
      <div className="bg-white rounded-2xl border border-slate-200/80 p-6 sm:p-8 shadow-xs space-y-6">
        <div>
          <h1 className="text-2xl sm:text-3xl font-extrabold text-slate-900 tracking-tight">
            Find Your Next Engineering Opportunity
          </h1>
          <p className="text-sm text-slate-500 mt-1">
            Browse verified tech jobs and internships directly from campus recruiters
          </p>
        </div>

        {/* Search & Filter Bar */}
        <div className="grid grid-cols-1 md:grid-cols-4 gap-3">
          <div className="relative md:col-span-2">
            <Search className="absolute left-3.5 top-3 w-4 h-4 text-slate-400" />
            <input
              type="text"
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
              placeholder="Job title, company, or skills (e.g. Java, Spring Boot)"
              className="w-full pl-10 pr-3 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:bg-white transition-all"
            />
          </div>

          <div className="relative">
            <MapPin className="absolute left-3.5 top-3 w-4 h-4 text-slate-400" />
            <input
              type="text"
              value={location}
              onChange={(e) => setLocation(e.target.value)}
              placeholder="Location (e.g. Pune, Remote)"
              className="w-full pl-10 pr-3 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-sm focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:bg-white transition-all"
            />
          </div>

          <div>
            <select
              value={jobType}
              onChange={(e) => setJobType(e.target.value)}
              className="w-full px-3 py-2.5 bg-slate-50 border border-slate-200 rounded-xl text-sm text-slate-700 focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:bg-white transition-all"
            >
              <option value="">All Employment Types</option>
              <option value="Full-Time">Full-Time</option>
              <option value="Internship">Internship</option>
              <option value="Contract">Contract</option>
              <option value="Part-Time">Part-Time</option>
            </select>
          </div>
        </div>

        {hasActiveFilters && (
          <div className="flex items-center justify-between text-xs pt-1">
            <span className="text-slate-500">
              Filtering results {keyword && `matching "${keyword}"`} {location && `in "${location}"`} {jobType && `(${jobType})`}
            </span>
            <button
              onClick={clearFilters}
              className="text-indigo-600 hover:text-indigo-700 font-semibold flex items-center gap-1"
            >
              <X className="w-3.5 h-3.5" />
              Reset filters
            </button>
          </div>
        )}
      </div>

      {/* Notification Toast */}
      {notification && (
        <div
          className={`p-4 rounded-xl border text-sm font-medium flex items-center justify-between ${
            notification.type === 'success'
              ? 'bg-emerald-50 border-emerald-200 text-emerald-800'
              : 'bg-rose-50 border-rose-200 text-rose-800'
          }`}
        >
          <div className="flex items-center gap-2">
            {notification.type === 'success' ? (
              <CheckCircle2 className="w-5 h-5 text-emerald-600 shrink-0" />
            ) : (
              <AlertCircle className="w-5 h-5 text-rose-600 shrink-0" />
            )}
            <span>{notification.message}</span>
          </div>
          <button
            onClick={() => setNotification(null)}
            className="text-xs font-bold hover:opacity-75"
          >
            ✕
          </button>
        </div>
      )}

      {/* Jobs Grid */}
      <div className="space-y-4">
        <div className="flex items-center justify-between">
          <p className="text-sm font-semibold text-slate-700">
            {loading ? 'Searching openings...' : `Showing ${jobs.length} open position${jobs.length === 1 ? '' : 's'}`}
          </p>
        </div>

        {loading ? (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {[1, 2, 3, 4].map((i) => (
              <div key={i} className="h-48 bg-white rounded-xl border border-slate-200 animate-pulse p-6" />
            ))}
          </div>
        ) : jobs.length > 0 ? (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {jobs.map((job) => (
              <JobCard
                key={job.id}
                job={job}
                onViewDetails={(j) => setSelectedJob(j)}
                onApply={handleApply}
                hasApplied={appliedJobIds.has(job.id)}
                isStudent={isStudent}
              />
            ))}
          </div>
        ) : (
          <div className="text-center py-16 bg-white rounded-2xl border border-slate-200/80 p-8 space-y-3">
            <Briefcase className="w-12 h-12 text-slate-300 mx-auto" />
            <h3 className="text-lg font-bold text-slate-900">No matching jobs found</h3>
            <p className="text-sm text-slate-500 max-w-sm mx-auto">
              Try adjusting your search keywords, clearing your filters, or check back later for new opportunities.
            </p>
            {hasActiveFilters && (
              <button
                onClick={clearFilters}
                className="mt-2 px-4 py-2 bg-indigo-600 text-white rounded-lg text-xs font-semibold hover:bg-indigo-700"
              >
                Clear Search Filters
              </button>
            )}
          </div>
        )}
      </div>

      {/* Job Details Modal */}
      {selectedJob && (
        <Modal
          isOpen={!!selectedJob}
          onClose={() => setSelectedJob(null)}
          title={selectedJob.title}
          maxWidth="xl"
        >
          <div className="space-y-5">
            <div className="flex items-start justify-between border-b border-slate-100 pb-4">
              <div>
                <div className="flex items-center gap-2">
                  <h4 className="font-bold text-slate-900 text-xl">{selectedJob.company}</h4>
                </div>
                <div className="flex flex-wrap items-center gap-3 text-xs text-slate-500 mt-1">
                  <span>{selectedJob.location}</span>
                  <span>•</span>
                  <span>{selectedJob.jobType}</span>
                  <span>•</span>
                  <span>
                    Posted on{' '}
                    {new Date(selectedJob.createdAt).toLocaleDateString(undefined, {
                      month: 'short',
                      day: 'numeric',
                      year: 'numeric',
                    })}
                  </span>
                </div>
              </div>
              {selectedJob.salary && (
                <div className="text-right">
                  <span className="text-xs text-slate-500">Compensation</span>
                  <p className="text-lg font-bold text-emerald-600">{selectedJob.salary}</p>
                </div>
              )}
            </div>

            <div>
              <h5 className="text-xs font-bold text-slate-900 uppercase tracking-wider mb-2">
                Job Description
              </h5>
              <div className="text-sm text-slate-700 leading-relaxed whitespace-pre-line bg-slate-50/50 p-4 rounded-xl border border-slate-100">
                {selectedJob.description}
              </div>
            </div>

            <div>
              <h5 className="text-xs font-bold text-slate-900 uppercase tracking-wider mb-2">
                Required Tech Stack & Skills
              </h5>
              <div className="flex flex-wrap gap-2">
                {selectedJob.skills.split(',').map((skill, idx) => (
                  <span
                    key={idx}
                    className="text-xs px-3 py-1 bg-indigo-50 text-indigo-700 border border-indigo-100 rounded-lg font-medium"
                  >
                    {skill.trim()}
                  </span>
                ))}
              </div>
            </div>

            <div className="pt-4 border-t border-slate-100 flex items-center justify-between">
              <button
                onClick={() => setSelectedJob(null)}
                className="px-4 py-2 border border-slate-200 rounded-lg text-sm font-medium text-slate-600 hover:bg-slate-50"
              >
                Close
              </button>

              {isStudent && (
                <button
                  onClick={() => handleApply(selectedJob)}
                  disabled={appliedJobIds.has(selectedJob.id) || applyLoading}
                  className={`px-5 py-2 rounded-lg text-sm font-semibold transition-all ${
                    appliedJobIds.has(selectedJob.id)
                      ? 'bg-slate-100 text-slate-400 cursor-not-allowed border border-slate-200'
                      : 'bg-indigo-600 hover:bg-indigo-700 text-white shadow-md shadow-indigo-100'
                  }`}
                >
                  {applyLoading
                    ? 'Submitting...'
                    : appliedJobIds.has(selectedJob.id)
                    ? 'Already Applied'
                    : 'Submit Application'}
                </button>
              )}
            </div>
          </div>
        </Modal>
      )}
    </div>
  );
};
