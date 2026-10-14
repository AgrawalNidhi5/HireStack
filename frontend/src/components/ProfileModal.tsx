import React, { useEffect, useState } from 'react';
import { UserProfile } from '../types';
import { authService } from '../services/authService';
import { useAuth } from '../context/AuthContext';
import { Modal } from './Modal';
import { User, Mail, Shield, Calendar, KeyRound, LogOut, CheckCircle2 } from 'lucide-react';

interface ProfileModalProps {
  isOpen: boolean;
  onClose: () => void;
}

export const ProfileModal: React.FC<ProfileModalProps> = ({ isOpen, onClose }) => {
  const { user, logout } = useAuth();
  const [profile, setProfile] = useState<UserProfile | null>(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (isOpen) {
      setLoading(true);
      authService
        .getProfile()
        .then((data) => setProfile(data))
        .catch((err) => console.error('Failed to load profile details', err))
        .finally(() => setLoading(false));
    }
  }, [isOpen]);

  if (!isOpen) return null;

  const roleBadgeStyle = () => {
    switch (user?.role) {
      case 'ADMIN':
        return 'bg-purple-100 text-purple-700 border-purple-200';
      case 'RECRUITER':
        return 'bg-indigo-100 text-indigo-700 border-indigo-200';
      default:
        return 'bg-emerald-100 text-emerald-700 border-emerald-200';
    }
  };

  return (
    <Modal isOpen={isOpen} onClose={onClose} title="Account & Profile Details" maxWidth="md">
      <div className="space-y-6">
        {/* User Identity Header */}
        <div className="flex items-center gap-4 p-4 rounded-xl bg-slate-50 border border-slate-200/80">
          <div className="w-14 h-14 rounded-2xl bg-indigo-600 flex items-center justify-center text-white text-xl font-bold shadow-md shadow-indigo-100">
            {user?.name?.charAt(0).toUpperCase() || 'U'}
          </div>
          <div className="flex-1 min-w-0">
            <h3 className="text-lg font-bold text-slate-900 truncate">{user?.name}</h3>
            <p className="text-xs text-slate-500 truncate">{user?.email}</p>
            <div className="mt-1.5 flex items-center gap-2">
              <span
                className={`inline-flex items-center gap-1 px-2.5 py-0.5 rounded-full text-[11px] font-bold border ${roleBadgeStyle()}`}
              >
                <Shield className="w-3 h-3" />
                {user?.role}
              </span>
              <span className="inline-flex items-center gap-1 text-[11px] text-emerald-600 font-medium">
                <CheckCircle2 className="w-3 h-3" />
                Active Session
              </span>
            </div>
          </div>
        </div>

        {/* Profile Attributes */}
        <div className="space-y-3">
          <h4 className="text-xs font-bold text-slate-500 uppercase tracking-wider">
            Account Specifications
          </h4>

          <div className="grid grid-cols-1 gap-2 text-sm">
            <div className="flex items-center justify-between p-3 rounded-lg border border-slate-100 bg-white">
              <div className="flex items-center gap-2 text-slate-600">
                <User className="w-4 h-4 text-slate-400" />
                <span className="text-xs font-medium">Database ID</span>
              </div>
              <span className="text-xs font-semibold text-slate-900 font-mono">
                #{profile?.id || user?.id || '—'}
              </span>
            </div>

            <div className="flex items-center justify-between p-3 rounded-lg border border-slate-100 bg-white">
              <div className="flex items-center gap-2 text-slate-600">
                <Mail className="w-4 h-4 text-slate-400" />
                <span className="text-xs font-medium">Verified Email</span>
              </div>
              <span className="text-xs font-medium text-slate-900">{profile?.email || user?.email}</span>
            </div>

            <div className="flex items-center justify-between p-3 rounded-lg border border-slate-100 bg-white">
              <div className="flex items-center gap-2 text-slate-600">
                <Calendar className="w-4 h-4 text-slate-400" />
                <span className="text-xs font-medium">Member Since</span>
              </div>
              <span className="text-xs text-slate-700">
                {profile?.createdAt
                  ? new Date(profile.createdAt).toLocaleDateString(undefined, {
                      month: 'long',
                      day: 'numeric',
                      year: 'numeric',
                    })
                  : 'Active Account'}
              </span>
            </div>

            <div className="flex items-center justify-between p-3 rounded-lg border border-slate-100 bg-white">
              <div className="flex items-center gap-2 text-slate-600">
                <KeyRound className="w-4 h-4 text-slate-400" />
                <span className="text-xs font-medium">Security Standard</span>
              </div>
              <span className="text-xs text-slate-700 font-medium">HMAC-SHA256 JWT</span>
            </div>
          </div>
        </div>

        {/* Modal Actions */}
        <div className="pt-4 border-t border-slate-100 flex items-center justify-between">
          <button
            onClick={() => {
              onClose();
              logout();
            }}
            className="inline-flex items-center gap-1.5 px-3.5 py-2 text-xs font-semibold text-rose-600 hover:bg-rose-50 rounded-lg transition-colors"
          >
            <LogOut className="w-4 h-4" />
            <span>Sign Out</span>
          </button>

          <button
            onClick={onClose}
            className="px-4 py-2 bg-slate-900 hover:bg-slate-800 text-white rounded-lg text-xs font-semibold transition-all shadow-xs"
          >
            Done
          </button>
        </div>
      </div>
    </Modal>
  );
};
