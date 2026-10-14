import React from 'react';
import { Job } from '../types';
import { MapPin, Briefcase, IndianRupee, ArrowRight, Sparkles, CheckCircle2 } from 'lucide-react';

interface JobCardProps {
  job: Job;
  onViewDetails: (job: Job) => void;
  onApply?: (job: Job) => void;
  hasApplied?: boolean;
  isStudent?: boolean;
}

export const JobCard: React.FC<JobCardProps> = ({
  job,
  onViewDetails,
  onApply,
  hasApplied = false,
  isStudent = false,
}) => {
  const skillsArray = job.skills ? job.skills.split(',').map((s) => s.trim()).filter(Boolean) : [];

  // Determine avatar color gradient based on company name
  const getCompanyBrand = (name: string) => {
    const lower = name.toLowerCase();
    if (lower.includes('razorpay')) return 'from-blue-600 to-indigo-700 text-white';
    if (lower.includes('swiggy')) return 'from-orange-500 to-amber-600 text-white';
    if (lower.includes('atlassian')) return 'from-sky-500 to-blue-700 text-white';
    if (lower.includes('cred')) return 'from-zinc-900 to-black text-white';
    if (lower.includes('microsoft')) return 'from-blue-500 to-cyan-600 text-white';
    if (lower.includes('flipkart')) return 'from-yellow-500 to-amber-600 text-slate-900';
    if (lower.includes('zomato')) return 'from-red-500 to-rose-700 text-white';
    if (lower.includes('phonepe')) return 'from-purple-600 to-violet-800 text-white';
    if (lower.includes('google')) return 'from-emerald-500 to-teal-700 text-white';
    return 'from-indigo-600 to-violet-600 text-white';
  };

  const getCompanyInitial = (name: string) => {
    return name ? name.substring(0, 2).toUpperCase() : 'HS';
  };

  return (
    <div className="bg-white rounded-2xl border border-slate-200/90 p-5 hover:border-indigo-400/80 hover:shadow-xl hover:shadow-indigo-500/5 hover:-translate-y-1 transition-all duration-300 flex flex-col justify-between group relative overflow-hidden">
      {/* Top subtle gradient highlight bar */}
      <div className="absolute top-0 inset-x-0 h-1 bg-gradient-to-r from-transparent via-indigo-500/30 to-transparent opacity-0 group-hover:opacity-100 transition-opacity" />

      <div>
        {/* Header with Company Logo + Title + Status */}
        <div className="flex items-start gap-3.5">
          <div
            className={`w-12 h-12 rounded-xl bg-gradient-to-tr ${getCompanyBrand(
              job.company
            )} flex items-center justify-center font-bold text-sm tracking-wide shadow-sm shrink-0`}
          >
            {getCompanyInitial(job.company)}
          </div>

          <div className="flex-1 min-w-0">
            <div className="flex items-center justify-between gap-2">
              <span className="text-xs font-semibold text-indigo-600 tracking-wide uppercase truncate">
                {job.company}
              </span>

              {job.active ? (
                <span className="inline-flex items-center gap-1.5 px-2 py-0.5 rounded-full text-[11px] font-semibold bg-emerald-50 text-emerald-700 border border-emerald-200/80 shrink-0">
                  <span className="w-1.5 h-1.5 rounded-full bg-emerald-500 animate-pulse" />
                  Actively Hiring
                </span>
              ) : (
                <span className="text-[11px] px-2 py-0.5 rounded-full bg-slate-100 text-slate-500 border border-slate-200 font-medium shrink-0">
                  Closed
                </span>
              )}
            </div>

            <h4 className="font-bold text-base sm:text-lg text-slate-900 group-hover:text-indigo-600 transition-colors line-clamp-1 mt-0.5">
              {job.title}
            </h4>
          </div>
        </div>

        {/* Location & Job Type Chips */}
        <div className="flex flex-wrap items-center gap-2 mt-3.5 text-xs text-slate-600">
          <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg bg-slate-100/80 font-medium">
            <MapPin className="w-3.5 h-3.5 text-slate-400" />
            {job.location}
          </span>
          <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg bg-slate-100/80 font-medium">
            <Briefcase className="w-3.5 h-3.5 text-slate-400" />
            {job.jobType}
          </span>
          {job.salary && (
            <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg bg-emerald-50 text-emerald-800 font-bold border border-emerald-200/60">
              <IndianRupee className="w-3.5 h-3.5 text-emerald-600" />
              {job.salary}
            </span>
          )}
        </div>

        {/* Snippet Description */}
        <p className="mt-3 text-xs sm:text-sm text-slate-600 line-clamp-2 leading-relaxed">
          {job.description}
        </p>

        {/* Skill Pills */}
        {skillsArray.length > 0 && (
          <div className="flex flex-wrap gap-1.5 mt-4">
            {skillsArray.slice(0, 4).map((skill, idx) => (
              <span
                key={idx}
                className="text-[11px] font-semibold px-2.5 py-1 bg-slate-50 text-slate-700 border border-slate-200/80 rounded-md"
              >
                {skill}
              </span>
            ))}
            {skillsArray.length > 4 && (
              <span className="text-[11px] font-medium px-2 py-1 text-slate-400">
                +{skillsArray.length - 4} more
              </span>
            )}
          </div>
        )}
      </div>

      {/* Footer Actions */}
      <div className="mt-5 pt-3.5 border-t border-slate-100 flex items-center justify-between gap-3">
        <button
          onClick={() => onViewDetails(job)}
          className="text-xs font-bold text-slate-600 group-hover:text-indigo-600 transition-colors flex items-center gap-1.5"
        >
          <span>Role Overview</span>
          <ArrowRight className="w-3.5 h-3.5 transition-transform group-hover:translate-x-0.5" />
        </button>

        {isStudent && onApply && job.active && (
          <button
            onClick={() => onApply(job)}
            disabled={hasApplied}
            className={`text-xs font-semibold px-4 py-2 rounded-xl transition-all flex items-center gap-1.5 ${
              hasApplied
                ? 'bg-emerald-50 text-emerald-700 border border-emerald-200 cursor-default'
                : 'bg-indigo-600 hover:bg-indigo-700 text-white shadow-sm shadow-indigo-200 active:scale-95'
            }`}
          >
            {hasApplied ? (
              <>
                <CheckCircle2 className="w-3.5 h-3.5" />
                <span>Applied</span>
              </>
            ) : (
              <>
                <span>Quick Apply</span>
                <Sparkles className="w-3.5 h-3.5" />
              </>
            )}
          </button>
        )}
      </div>
    </div>
  );
};
