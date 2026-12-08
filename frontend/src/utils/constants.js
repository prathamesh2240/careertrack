export const APPLICATION_STATUSES = [
  { value: 'SAVED', label: 'Saved', color: '#64748b', badgeClass: 'bg-slate-100 text-slate-700 border-slate-200' },
  { value: 'APPLIED', label: 'Applied', color: '#4f46e5', badgeClass: 'bg-indigo-50 text-indigo-700 border-indigo-200' },
  { value: 'ASSESSMENT', label: 'Assessment', color: '#d97706', badgeClass: 'bg-amber-50 text-amber-700 border-amber-200' },
  { value: 'INTERVIEW', label: 'Interview', color: '#0284c7', badgeClass: 'bg-sky-50 text-sky-700 border-sky-200' },
  { value: 'SELECTED', label: 'Selected', color: '#059669', badgeClass: 'bg-emerald-50 text-emerald-700 border-emerald-200' },
  { value: 'REJECTED', label: 'Rejected', color: '#e11d48', badgeClass: 'bg-rose-50 text-rose-700 border-rose-200' },
  { value: 'WITHDRAWN', label: 'Withdrawn', color: '#71717a', badgeClass: 'bg-zinc-100 text-zinc-600 border-zinc-200' },
];

export const JOB_TYPES = [
  { value: 'REMOTE', label: 'Remote' },
  { value: 'HYBRID', label: 'Hybrid' },
  { value: 'ONSITE', label: 'On-site' },
];

export const EMPLOYMENT_TYPES = [
  { value: 'FULL_TIME', label: 'Full-Time' },
  { value: 'INTERNSHIP', label: 'Internship' },
  { value: 'CONTRACT', label: 'Contract' },
  { value: 'PART_TIME', label: 'Part-Time' },
];

export const INTERVIEW_TYPES = [
  { value: 'VIDEO', label: 'Video Call' },
  { value: 'PHONE', label: 'Phone Screen' },
  { value: 'TECHNICAL', label: 'Technical Round' },
  { value: 'SYSTEM_DESIGN', label: 'System Design' },
  { value: 'HR', label: 'HR / Behavioral' },
  { value: 'ONSITE', label: 'On-site' },
  { value: 'ASSESSMENT', label: 'Live Assessment' },
];

export const INTERVIEW_RESULTS = [
  { value: 'PENDING', label: 'Pending', badgeClass: 'bg-amber-50 text-amber-700 border-amber-200' },
  { value: 'PASSED', label: 'Passed', badgeClass: 'bg-emerald-50 text-emerald-700 border-emerald-200' },
  { value: 'FAILED', label: 'Failed', badgeClass: 'bg-rose-50 text-rose-700 border-rose-200' },
  { value: 'RESCHEDULED', label: 'Rescheduled', badgeClass: 'bg-sky-50 text-sky-700 border-sky-200' },
  { value: 'CANCELLED', label: 'Cancelled', badgeClass: 'bg-slate-100 text-slate-600 border-slate-200' },
];

export const getStatusMeta = (status) =>
  APPLICATION_STATUSES.find((s) => s.value === status) || APPLICATION_STATUSES[0];

export const getInterviewResultMeta = (result) =>
  INTERVIEW_RESULTS.find((r) => r.value === result) || INTERVIEW_RESULTS[0];

export const formatEnumLabel = (val) => {
  if (!val) return '—';
  return val
    .toLowerCase()
    .split('_')
    .map((w) => w.charAt(0).toUpperCase() + w.slice(1))
    .join(' ');
};
