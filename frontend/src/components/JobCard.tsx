import React from 'react';
import { Job } from '../types';
import { Building2, MapPin, Briefcase, IndianRupee, ArrowRight } from 'lucide-react';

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
  const skillsArray = job.skills.split(',').map((s) => s.trim()).filter(Boolean);

  return (
    <div className="bg-white rounded-xl border border-slate-200/80 p-5 hover:border-indigo-300 hover:shadow-md transition-all duration-200 flex flex-col justify-between group">
      <div>
        <div className="flex items-start justify-between gap-3">
          <div>
            <h4 className="font-semibold text-lg text-slate-900 group-hover:text-indigo-600 transition-colors">
              {job.title}
            </h4>
            <div className="flex items-center gap-1.5 text-slate-600 font-medium text-sm mt-0.5">
              <Building2 className="w-4 h-4 text-slate-400" />
              <span>{job.company}</span>
            </div>
          </div>
          {!job.active && (
            <span className="text-xs px-2 py-0.5 rounded-full bg-slate-100 text-slate-600 border border-slate-200 font-medium">
              Closed
            </span>
          )}
        </div>

        <div className="flex flex-wrap items-center gap-y-1.5 gap-x-4 mt-3 text-xs text-slate-500">
          <div className="flex items-center gap-1">
            <MapPin className="w-3.5 h-3.5 text-slate-400" />
            <span>{job.location}</span>
          </div>
          <div className="flex items-center gap-1">
            <Briefcase className="w-3.5 h-3.5 text-slate-400" />
            <span>{job.jobType}</span>
          </div>
          {job.salary && (
            <div className="flex items-center gap-1 text-slate-700 font-medium">
              <IndianRupee className="w-3.5 h-3.5 text-slate-400" />
              <span>{job.salary}</span>
            </div>
          )}
        </div>

        <p className="mt-3 text-sm text-slate-600 line-clamp-2 leading-relaxed">
          {job.description}
        </p>

        {skillsArray.length > 0 && (
          <div className="flex flex-wrap gap-1.5 mt-3.5">
            {skillsArray.slice(0, 4).map((skill, idx) => (
              <span
                key={idx}
                className="text-xs px-2 py-0.5 bg-slate-100 text-slate-600 rounded-md font-medium"
              >
                {skill}
              </span>
            ))}
            {skillsArray.length > 4 && (
              <span className="text-xs px-1.5 py-0.5 text-slate-400">
                +{skillsArray.length - 4}
              </span>
            )}
          </div>
        )}
      </div>

      <div className="mt-5 pt-4 border-t border-slate-100 flex items-center justify-between gap-3">
        <button
          onClick={() => onViewDetails(job)}
          className="text-xs font-semibold text-slate-600 hover:text-indigo-600 transition-colors flex items-center gap-1"
        >
          View Details
          <ArrowRight className="w-3.5 h-3.5" />
        </button>

        {isStudent && onApply && job.active && (
          <button
            onClick={() => onApply(job)}
            disabled={hasApplied}
            className={`text-xs font-medium px-3.5 py-1.5 rounded-lg transition-all ${
              hasApplied
                ? 'bg-slate-100 text-slate-400 cursor-not-allowed border border-slate-200'
                : 'bg-indigo-600 hover:bg-indigo-700 text-white shadow-xs hover:shadow-indigo-100'
            }`}
          >
            {hasApplied ? 'Applied' : 'Apply Now'}
          </button>
        )}
      </div>
    </div>
  );
};
