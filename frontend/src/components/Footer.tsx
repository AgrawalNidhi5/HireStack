import React from 'react';
import { Layers, Heart } from 'lucide-react';
import { Link } from 'react-router-dom';

export const Footer: React.FC = () => {
  return (
    <footer className="mt-auto bg-white border-t border-slate-200">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-10">
        <div className="grid grid-cols-1 md:grid-cols-4 gap-8">
          <div className="md:col-span-2 space-y-3">
            <div className="flex items-center gap-2">
              <div className="w-7 h-7 rounded-lg bg-indigo-600 flex items-center justify-center text-white">
                <Layers className="w-4 h-4" />
              </div>
              <span className="font-bold text-slate-900 tracking-tight text-lg">
                Hire<span className="text-indigo-600">Stack</span>
              </span>
            </div>
            <p className="text-sm text-slate-600 max-w-sm">
              The modern job portal and recruitment pipeline platform. Engineered with Spring Boot 4, MySQL, and React TypeScript.
            </p>
          </div>

          <div>
            <h4 className="text-xs font-semibold text-slate-900 uppercase tracking-wider mb-3">
              Platform
            </h4>
            <ul className="space-y-2 text-sm text-slate-600">
              <li>
                <Link to="/jobs" className="hover:text-indigo-600 transition-colors">
                  Browse Openings
                </Link>
              </li>
              <li>
                <Link to="/login" className="hover:text-indigo-600 transition-colors">
                  Student Portal
                </Link>
              </li>
              <li>
                <Link to="/login" className="hover:text-indigo-600 transition-colors">
                  Recruiter Console
                </Link>
              </li>
            </ul>
          </div>

          <div>
            <h4 className="text-xs font-semibold text-slate-900 uppercase tracking-wider mb-3">
              Technology
            </h4>
            <ul className="space-y-2 text-sm text-slate-600">
              <li>Java 17 & Spring Boot</li>
              <li>Spring Security & JJWT</li>
              <li>Spring Data JPA & MySQL</li>
              <li>React 19 & Tailwind CSS</li>
            </ul>
          </div>
        </div>

        <div className="mt-10 pt-6 border-t border-slate-100 flex flex-col sm:flex-row items-center justify-between gap-4 text-xs text-slate-500">
          <p>© {new Date().getFullYear()} HireStack. Built for campus recruitment and interview defense.</p>
          <div className="flex items-center gap-4">
            <span className="flex items-center gap-1 text-slate-600">
              Crafted with <Heart className="w-3.5 h-3.5 text-rose-500 fill-rose-500" /> by Nidhi
            </span>
          </div>
        </div>
      </div>
    </footer>
  );
};
