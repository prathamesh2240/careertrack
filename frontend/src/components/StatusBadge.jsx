import { getStatusMeta, getInterviewResultMeta } from '../utils/constants';

export function ApplicationStatusBadge({ status }) {
  const meta = getStatusMeta(status);
  return (
    <span
      className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium border ${meta.badgeClass}`}
    >
      {meta.label}
    </span>
  );
}

export function InterviewResultBadge({ result }) {
  const meta = getInterviewResultMeta(result);
  return (
    <span
      className={`inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium border ${meta.badgeClass}`}
    >
      {meta.label}
    </span>
  );
}
