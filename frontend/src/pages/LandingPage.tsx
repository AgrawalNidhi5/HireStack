import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Job } from '../types';
import { jobService } from '../services/jobService';
import { JobCard } from '../components/JobCard';
import { Modal } from '../components/Modal';
import { useAuth } from '../context/AuthContext';
import {
  Briefcase,
  Users,
  CheckCircle2,
  ArrowRight,
  Sparkles,
  ShieldCheck,
  TrendingUp,
  Building,
} from 'lucide-react';

export const LandingPage: React.FC = () => {
  const { isAuthenticated, isStudent, isRecruiter } = useAuth();
  const navigate = useNavigate();
  const [featuredJobs, setFeaturedJobs] = useState<Job[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [selectedJob, setSelectedJob] = useState<Job | null>(null);

  useEffect(() => {
    const fetchJobs = async () => {
      try {
        const jobs = await jobService.getJobs();
        setFeaturedJobs(jobs.slice(0, 4));
      } catch (err) {
        console.error('Failed to load featured jobs', err);
      } finally {
        setLoading(false);
      }
    };
    fetchJobs();
  }, []);

  return (
    <div className="space-y-16 py-8">
      {/* Hero Section */}
      <section className="relative overflow-hidden bg-white border-y border-slate-200/80 -mt-8 py-20 px-4 sm:px-6 lg:px-8">
        <div className="max-w-5xl mx-auto text-center space-y-6">
          <div className="inline-flex items-center gap-2 px-3 py-1.5 rounded-full bg-indigo-50 border border-indigo-100 text-indigo-700 text-xs font-semibold">
            <Sparkles className="w-3.5 h-3.5 text-indigo-600" />
            <span>Next-Generation Campus Recruitment Platform</span>
          </div>

          <h1 className="text-4xl sm:text-5xl lg:text-6xl font-extrabold text-slate-900 tracking-tight leading-tight">
            Connect with top tech careers. <br />
            <span className="bg-gradient-to-r from-indigo-600 to-violet-600 bg-clip-text text-transparent">
              Streamline your hiring.
            </span>
          </h1>

          <p className="max-w-2xl mx-auto text-lg text-slate-600 leading-relaxed">
            HireStack empowers students to discover opportunities and track applications in real-time, while giving recruiters a seamless candidate pipeline with granular status control.
          </p>

          <div className="flex flex-wrap items-center justify-center gap-3 pt-4">
            {isAuthenticated ? (
              <button
                onClick={() => navigate(isStudent ? '/student/dashboard' : '/recruiter/dashboard')}
                className="px-6 py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl shadow-md shadow-indigo-100 transition-all flex items-center gap-2"
              >
                Go to Dashboard
                <ArrowRight className="w-4 h-4" />
              </button>
            ) : (
              <>
                <Link
                  to="/register?role=STUDENT"
                  className="px-6 py-3 bg-indigo-600 hover:bg-indigo-700 text-white font-semibold rounded-xl shadow-md shadow-indigo-100 transition-all flex items-center gap-2"
                >
                  Join as Student
                  <ArrowRight className="w-4 h-4" />
                </Link>
                <Link
                  to="/register?role=RECRUITER"
                  className="px-6 py-3 bg-white hover:bg-slate-50 text-slate-800 font-semibold border border-slate-300 rounded-xl transition-all"
                >
                  Post Jobs as Recruiter
                </Link>
              </>
            )}
            <Link
              to="/jobs"
              className="px-6 py-3 text-slate-600 hover:text-slate-900 font-medium transition-colors"
            >
              Browse All Jobs →
            </Link>
          </div>
        </div>
      </section>

      {/* Companies Logo Strip */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 -mt-8">
        <p className="text-center text-xs font-semibold text-slate-400 uppercase tracking-widest mb-4">
          Top Tech Teams Actively Hiring on HireStack
        </p>
        <div className="flex flex-wrap items-center justify-center gap-6 sm:gap-10 py-3 px-6 bg-white rounded-2xl border border-slate-200/70 shadow-xs">
          <span className="font-black text-sm sm:text-base tracking-tight text-blue-600">Razorpay</span>
          <span className="font-black text-sm sm:text-base tracking-tight text-orange-500">Swiggy</span>
          <span className="font-black text-sm sm:text-base tracking-tight text-sky-600">Atlassian</span>
          <span className="font-black text-sm sm:text-base tracking-tight text-zinc-900">CRED</span>
          <span className="font-black text-sm sm:text-base tracking-tight text-blue-500">Microsoft</span>
          <span className="font-black text-sm sm:text-base tracking-tight text-amber-500">Flipkart</span>
          <span className="font-black text-sm sm:text-base tracking-tight text-red-500">Zomato</span>
          <span className="font-black text-sm sm:text-base tracking-tight text-purple-600">PhonePe</span>
        </div>
      </section>

      {/* Feature Highlights */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
          <div className="p-6 bg-white rounded-2xl border border-slate-200/80 shadow-xs space-y-3">
            <div className="w-10 h-10 rounded-xl bg-blue-50 text-blue-600 flex items-center justify-center">
              <ShieldCheck className="w-5 h-5" />
            </div>
            <h3 className="text-lg font-bold text-slate-900">Guaranteed Idempotency</h3>
            <p className="text-sm text-slate-600 leading-relaxed">
              Dual-layer duplicate application prevention at the JPA service layer and MySQL database unique constraints ensures zero accidental duplicate submissions.
            </p>
          </div>

          <div className="p-6 bg-white rounded-2xl border border-slate-200/80 shadow-xs space-y-3">
            <div className="w-10 h-10 rounded-xl bg-purple-50 text-purple-600 flex items-center justify-center">
              <TrendingUp className="w-5 h-5" />
            </div>
            <h3 className="text-lg font-bold text-slate-900">Live Status Pipeline</h3>
            <p className="text-sm text-slate-600 leading-relaxed">
              Granular candidate tracking from Applied, Shortlisted, Interview to Selected and Rejected, reflecting immediately across student and recruiter dashboards.
            </p>
          </div>

          <div className="p-6 bg-white rounded-2xl border border-slate-200/80 shadow-xs space-y-3">
            <div className="w-10 h-10 rounded-xl bg-indigo-50 text-indigo-600 flex items-center justify-center">
              <Building className="w-5 h-5" />
            </div>
            <h3 className="text-lg font-bold text-slate-900">Strict Ownership Security</h3>
            <p className="text-sm text-slate-600 leading-relaxed">
              Role-based Spring Security filter chain with JWT authorization guarantees that recruiters only manage applicants for their own verified jobs.
            </p>
          </div>
        </div>
      </section>

      {/* Featured Jobs Section */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 space-y-6">
        <div className="flex items-center justify-between">
          <div>
            <h2 className="text-2xl font-bold text-slate-900">Featured Job Openings</h2>
            <p className="text-sm text-slate-600 mt-1">
              Explore recently posted opportunities from verified employers
            </p>
          </div>
          <Link
            to="/jobs"
            className="text-sm font-semibold text-indigo-600 hover:text-indigo-700 flex items-center gap-1"
          >
            View all jobs
            <ArrowRight className="w-4 h-4" />
          </Link>
        </div>

        {loading ? (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {[1, 2].map((i) => (
              <div key={i} className="h-44 bg-white rounded-xl border border-slate-200 animate-pulse p-6" />
            ))}
          </div>
        ) : featuredJobs.length > 0 ? (
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            {featuredJobs.map((job) => (
              <JobCard
                key={job.id}
                job={job}
                onViewDetails={(j) => setSelectedJob(j)}
                onApply={() => navigate('/jobs')}
                isStudent={isStudent}
              />
            ))}
          </div>
        ) : (
          <div className="text-center py-12 bg-white rounded-2xl border border-slate-200 p-8">
            <Briefcase className="w-10 h-10 text-slate-300 mx-auto mb-3" />
            <p className="text-slate-600 font-medium">No open positions found.</p>
          </div>
        )}
      </section>

      {/* Quick Demo Credentials Box */}
      <section className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="bg-slate-900 text-white rounded-2xl p-8 border border-slate-800 shadow-xl flex flex-col md:flex-row items-center justify-between gap-6">
          <div className="space-y-2 text-center md:text-left">
            <h3 className="text-xl font-bold">Interview Demo Accounts Ready</h3>
            <p className="text-sm text-slate-300 max-w-xl">
              You can instantly test HireStack using the seeded accounts: <br />
              <span className="text-indigo-300 font-mono">nidhi@test.com</span> (Student) or{' '}
              <span className="text-indigo-300 font-mono">recruiter@hirestack.com</span> (Recruiter).
            </p>
          </div>
          <Link
            to="/login"
            className="px-6 py-3 bg-white text-slate-900 hover:bg-slate-100 font-semibold rounded-xl text-sm whitespace-nowrap transition-colors"
          >
            Go to Quick Login
          </Link>
        </div>
      </section>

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
              {isStudent && (
                <button
                  onClick={() => {
                    setSelectedJob(null);
                    navigate('/jobs');
                  }}
                  className="px-4 py-2 bg-indigo-600 hover:bg-indigo-700 text-white rounded-lg text-sm font-semibold"
                >
                  Apply via Jobs Page
                </button>
              )}
            </div>
          </div>
        </Modal>
      )}
    </div>
  );
};
