import React from 'react';
import { Link } from 'react-router-dom';
import { AlertTriangle, ArrowLeft } from 'lucide-react';

interface NotFoundPageProps {
  unauthorized?: boolean;
}

export const NotFoundPage: React.FC<NotFoundPageProps> = ({ unauthorized = false }) => {
  return (
    <div className="min-h-[70vh] flex items-center justify-center px-4 py-12">
      <div className="max-w-md w-full bg-white p-8 rounded-2xl border border-slate-200/80 shadow-xl text-center space-y-5">
        <div className="w-14 h-14 bg-amber-50 text-amber-600 rounded-2xl flex items-center justify-center mx-auto">
          <AlertTriangle className="w-8 h-8" />
        </div>

        <div>
          <h2 className="text-2xl font-bold text-slate-900">
            {unauthorized ? '403 - Access Forbidden' : '404 - Page Not Found'}
          </h2>
          <p className="text-sm text-slate-600 mt-2 leading-relaxed">
            {unauthorized
              ? 'You do not have the necessary permissions to access this recruiter or administrative page.'
              : "The page you're searching for doesn't exist or has been moved to another location."}
          </p>
        </div>

        <div className="pt-2">
          <Link
            to="/"
            className="inline-flex items-center gap-2 px-5 py-2.5 bg-indigo-600 hover:bg-indigo-700 text-white rounded-xl text-sm font-semibold transition-all shadow-md shadow-indigo-100"
          >
            <ArrowLeft className="w-4 h-4" />
            <span>Return to HireStack Home</span>
          </Link>
        </div>
      </div>
    </div>
  );
};
