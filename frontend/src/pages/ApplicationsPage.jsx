import { useEffect, useState, useCallback } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  Search,
  Plus,
  Eye,
  Pencil,
  Trash2,
  Briefcase,
  ChevronLeft,
  ChevronRight,
  ExternalLink,
} from 'lucide-react';
import { applicationsApi } from '../api/services';
import { extractErrorMessage } from '../api/client';
import { useToast } from '../context/ToastContext';
import { APPLICATION_STATUSES, formatEnumLabel } from '../utils/constants';
import { ApplicationStatusBadge } from '../components/StatusBadge';
import EmptyState from '../components/EmptyState';
import ConfirmDialog from '../components/ConfirmDialog';

export default function ApplicationsPage() {
  const navigate = useNavigate();
  const { showToast } = useToast();

  const [applications, setApplications] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [search, setSearch] = useState('');
  const [debouncedSearch, setDebouncedSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [sortBy, setSortBy] = useState('appliedDate');
  const [sortDir, setSortDir] = useState('desc');
  const [loading, setLoading] = useState(true);
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedSearch(search);
      setPage(0);
    }, 300);
    return () => clearTimeout(timer);
  }, [search]);

  const fetchApplications = useCallback(async () => {
    setLoading(true);
    try {
      const data = await applicationsApi.getAll({
        page,
        size: 10,
        sortBy,
        sortDir,
        status: statusFilter || undefined,
        search: debouncedSearch || undefined,
      });
      setApplications(data.content || []);
      setTotalPages(data.totalPages || 0);
      setTotalElements(data.totalElements || 0);
    } catch (err) {
      showToast(extractErrorMessage(err, 'Failed to load applications'), 'error');
    } finally {
      setLoading(false);
    }
  }, [page, sortBy, sortDir, statusFilter, debouncedSearch, showToast]);

  useEffect(() => {
    fetchApplications();
  }, [fetchApplications]);

  const handleDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      await applicationsApi.remove(deleteTarget.id);
      showToast('Application deleted');
      setDeleteTarget(null);
      fetchApplications();
    } catch (err) {
      showToast(extractErrorMessage(err, 'Failed to delete application'), 'error');
    } finally {
      setDeleting(false);
    }
  };

  return (
    <div className="space-y-5">
      {/* Toolbar */}
      <div className="card p-4 flex flex-col md:flex-row md:items-center justify-between gap-3">
        <div className="flex flex-col sm:flex-row gap-3 flex-1">
          <div className="relative flex-1 max-w-sm">
            <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
            <input
              type="text"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Search company, role, location..."
              className="input-field pl-9"
            />
          </div>

          <select
            value={statusFilter}
            onChange={(e) => {
              setStatusFilter(e.target.value);
              setPage(0);
            }}
            className="input-field sm:w-44"
          >
            <option value="">All Statuses</option>
            {APPLICATION_STATUSES.map((s) => (
              <option key={s.value} value={s.value}>
                {s.label}
              </option>
            ))}
          </select>

          <select
            value={`${sortBy}:${sortDir}`}
            onChange={(e) => {
              const [field, dir] = e.target.value.split(':');
              setSortBy(field);
              setSortDir(dir);
              setPage(0);
            }}
            className="input-field sm:w-48"
          >
            <option value="appliedDate:desc">Applied Date (Newest)</option>
            <option value="appliedDate:asc">Applied Date (Oldest)</option>
            <option value="updatedAt:desc">Recently Updated</option>
            <option value="companyName:asc">Company (A - Z)</option>
          </select>
        </div>

        <button onClick={() => navigate('/applications/new')} className="btn-primary shrink-0">
          <Plus className="w-4 h-4" />
          Add Application
        </button>
      </div>

      {/* Table or Empty */}
      {loading ? (
        <div className="card p-6 space-y-3 animate-pulse">
          {[...Array(5)].map((_, i) => (
            <div key={i} className="h-12 bg-slate-100 rounded-lg" />
          ))}
        </div>
      ) : applications.length === 0 ? (
        <EmptyState
          icon={Briefcase}
          title="No matching job applications"
          description={
            search || statusFilter
              ? 'Try clearing your search or status filter.'
              : 'Add your first job application to start tracking your progress.'
          }
          action={
            <button onClick={() => navigate('/applications/new')} className="btn-primary">
              <Plus className="w-4 h-4" /> Add Application
            </button>
          }
        />
      ) : (
        <div className="card overflow-hidden">
          <div className="overflow-x-auto">
            <table className="min-w-full divide-y divide-slate-200 text-sm">
              <thead className="bg-slate-50/80 text-xs font-semibold uppercase tracking-wider text-slate-500">
                <tr>
                  <th className="px-5 py-3.5 text-left">Role &amp; Company</th>
                  <th className="px-5 py-3.5 text-left">Type / Location</th>
                  <th className="px-5 py-3.5 text-left">Applied Date</th>
                  <th className="px-5 py-3.5 text-left">Status</th>
                  <th className="px-5 py-3.5 text-left">Interviews</th>
                  <th className="px-5 py-3.5 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 bg-white">
                {applications.map((app) => (
                  <tr key={app.id} className="hover:bg-slate-50/70 transition-colors">
                    <td className="px-5 py-3.5">
                      <Link
                        to={`/applications/${app.id}`}
                        className="font-semibold text-slate-900 hover:text-indigo-600 block"
                      >
                        {app.jobTitle}
                      </Link>
                      <div className="flex items-center gap-1.5 text-xs text-slate-500 mt-0.5">
                        <span>{app.companyName}</span>
                        {app.jobUrl && (
                          <a
                            href={app.jobUrl}
                            target="_blank"
                            rel="noreferrer"
                            className="text-indigo-500 hover:text-indigo-700"
                            title="Open job posting"
                          >
                            <ExternalLink className="w-3 h-3" />
                          </a>
                        )}
                      </div>
                    </td>
                    <td className="px-5 py-3.5 text-slate-600">
                      <div>{app.jobLocation || '—'}</div>
                      <div className="text-xs text-slate-400">
                        {formatEnumLabel(app.employmentType)}
                        {app.jobType ? ` · ${formatEnumLabel(app.jobType)}` : ''}
                      </div>
                    </td>
                    <td className="px-5 py-3.5 text-slate-600 whitespace-nowrap">
                      {app.appliedDate || '—'}
                    </td>
                    <td className="px-5 py-3.5 whitespace-nowrap">
                      <ApplicationStatusBadge status={app.status} />
                    </td>
                    <td className="px-5 py-3.5 text-slate-600">
                      {app.interviewCount || 0}
                    </td>
                    <td className="px-5 py-3.5 text-right whitespace-nowrap">
                      <div className="inline-flex items-center gap-1">
                        <Link
                          to={`/applications/${app.id}`}
                          className="p-1.5 rounded-lg text-slate-500 hover:bg-slate-100 hover:text-slate-900"
                          title="View details"
                        >
                          <Eye className="w-4 h-4" />
                        </Link>
                        <Link
                          to={`/applications/${app.id}/edit`}
                          className="p-1.5 rounded-lg text-slate-500 hover:bg-slate-100 hover:text-indigo-600"
                          title="Edit"
                        >
                          <Pencil className="w-4 h-4" />
                        </Link>
                        <button
                          onClick={() => setDeleteTarget(app)}
                          className="p-1.5 rounded-lg text-slate-500 hover:bg-rose-50 hover:text-rose-600"
                          title="Delete"
                        >
                          <Trash2 className="w-4 h-4" />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          {/* Pagination */}
          <div className="px-5 py-3.5 border-t border-slate-200 bg-slate-50/50 flex items-center justify-between text-xs text-slate-600">
            <span>
              Showing page <strong>{page + 1}</strong> of <strong>{Math.max(1, totalPages)}</strong> ({totalElements}{' '}
              total)
            </span>
            <div className="flex items-center gap-2">
              <button
                disabled={page === 0}
                onClick={() => setPage((p) => Math.max(0, p - 1))}
                className="btn-secondary px-2.5 py-1.5 text-xs"
              >
                <ChevronLeft className="w-4 h-4" /> Prev
              </button>
              <button
                disabled={page + 1 >= totalPages}
                onClick={() => setPage((p) => p + 1)}
                className="btn-secondary px-2.5 py-1.5 text-xs"
              >
                Next <ChevronRight className="w-4 h-4" />
              </button>
            </div>
          </div>
        </div>
      )}

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Delete application"
        message={`Remove "${deleteTarget?.jobTitle}" at ${deleteTarget?.companyName}? Linked interviews will also be deleted.`}
        loading={deleting}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
