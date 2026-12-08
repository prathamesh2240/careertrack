import { useEffect, useState, useCallback } from 'react';
import {
  Plus,
  Search,
  CalendarClock,
  Pencil,
  Trash2,
  ExternalLink,
  X,
} from 'lucide-react';
import { interviewsApi, applicationsApi } from '../api/services';
import { extractErrorMessage } from '../api/client';
import { useToast } from '../context/ToastContext';
import {
  INTERVIEW_TYPES,
  INTERVIEW_RESULTS,
  formatEnumLabel,
} from '../utils/constants';
import { InterviewResultBadge } from '../components/StatusBadge';
import EmptyState from '../components/EmptyState';
import ConfirmDialog from '../components/ConfirmDialog';

const EMPTY_FORM = {
  jobApplicationId: '',
  interviewDateTime: '',
  interviewRound: '',
  interviewType: 'TECHNICAL',
  locationOrUrl: '',
  preparationNotes: '',
  feedback: '',
  result: 'PENDING',
};

function toLocalInputValue(isoString) {
  if (!isoString) return '';
  const d = new Date(isoString);
  const pad = (n) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(
    d.getHours()
  )}:${pad(d.getMinutes())}`;
}

export default function InterviewsPage() {
  const { showToast } = useToast();

  const [interviews, setInterviews] = useState([]);
  const [applications, setApplications] = useState([]);
  const [search, setSearch] = useState('');
  const [resultFilter, setResultFilter] = useState('');
  const [loading, setLoading] = useState(true);

  const [modalOpen, setModalOpen] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(EMPTY_FORM);
  const [saving, setSaving] = useState(false);

  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  const fetchInterviews = useCallback(async () => {
    setLoading(true);
    try {
      const data = await interviewsApi.getAll({
        size: 50,
        result: resultFilter || undefined,
        search: search || undefined,
      });
      setInterviews(data.content || []);
    } catch (err) {
      showToast(extractErrorMessage(err, 'Failed to load interviews'), 'error');
    } finally {
      setLoading(false);
    }
  }, [resultFilter, search, showToast]);

  useEffect(() => {
    fetchInterviews();
  }, [fetchInterviews]);

  useEffect(() => {
    applicationsApi
      .getAll({ size: 100 })
      .then((res) => setApplications(res.content || []))
      .catch(() => {});
  }, []);

  const openCreate = () => {
    setEditingId(null);
    setForm({
      ...EMPTY_FORM,
      jobApplicationId: applications[0]?.id ? String(applications[0].id) : '',
    });
    setModalOpen(true);
  };

  const openEdit = (iv) => {
    setEditingId(iv.id);
    setForm({
      jobApplicationId: String(iv.jobApplicationId),
      interviewDateTime: toLocalInputValue(iv.interviewDateTime),
      interviewRound: iv.interviewRound || '',
      interviewType: iv.interviewType || 'TECHNICAL',
      locationOrUrl: iv.locationOrUrl || '',
      preparationNotes: iv.preparationNotes || '',
      feedback: iv.feedback || '',
      result: iv.result || 'PENDING',
    });
    setModalOpen(true);
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const payload = {
        jobApplicationId: Number(form.jobApplicationId),
        interviewDateTime: new Date(form.interviewDateTime).toISOString(),
        interviewRound: form.interviewRound,
        interviewType: form.interviewType,
        locationOrUrl: form.locationOrUrl || null,
        preparationNotes: form.preparationNotes || null,
        feedback: form.feedback || null,
        result: form.result,
      };
      if (editingId) {
        await interviewsApi.update(editingId, payload);
        showToast('Interview updated');
      } else {
        await interviewsApi.create(payload);
        showToast('Interview scheduled');
      }
      setModalOpen(false);
      fetchInterviews();
    } catch (err) {
      showToast(extractErrorMessage(err, 'Failed to save interview'), 'error');
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      await interviewsApi.remove(deleteTarget.id);
      showToast('Interview deleted');
      setDeleteTarget(null);
      fetchInterviews();
    } catch (err) {
      showToast(extractErrorMessage(err, 'Failed to delete interview'), 'error');
    } finally {
      setDeleting(false);
    }
  };

  return (
    <div className="space-y-5">
      <div className="card p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div className="flex flex-col sm:flex-row gap-3 flex-1">
          <div className="relative flex-1 max-w-sm">
            <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
            <input
              type="text"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Search company, role, round..."
              className="input-field pl-9"
            />
          </div>
          <select
            value={resultFilter}
            onChange={(e) => setResultFilter(e.target.value)}
            className="input-field sm:w-44"
          >
            <option value="">All Results</option>
            {INTERVIEW_RESULTS.map((r) => (
              <option key={r.value} value={r.value}>
                {r.label}
              </option>
            ))}
          </select>
        </div>
        <button onClick={openCreate} disabled={applications.length === 0} className="btn-primary">
          <Plus className="w-4 h-4" /> Schedule Interview
        </button>
      </div>

      {loading ? (
        <div className="card p-6 space-y-3 animate-pulse">
          {[...Array(4)].map((_, i) => (
            <div key={i} className="h-16 bg-slate-100 rounded-lg" />
          ))}
        </div>
      ) : interviews.length === 0 ? (
        <EmptyState
          icon={CalendarClock}
          title="No interviews scheduled"
          description={
            applications.length === 0
              ? 'Add a job application first, then schedule interviews for it.'
              : 'Keep track of upcoming rounds, meeting links, prep notes, and feedback.'
          }
          action={
            applications.length > 0 && (
              <button onClick={openCreate} className="btn-primary">
                <Plus className="w-4 h-4" /> Schedule Interview
              </button>
            )
          }
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {interviews.map((iv) => (
            <div key={iv.id} className="card p-5 flex flex-col justify-between gap-4">
              <div>
                <div className="flex items-start justify-between gap-2">
                  <div>
                    <h3 className="font-semibold text-slate-900">{iv.interviewRound}</h3>
                    <p className="text-sm text-indigo-600 font-medium">
                      {iv.companyName} · {iv.jobTitle}
                    </p>
                  </div>
                  <InterviewResultBadge result={iv.result} />
                </div>

                <div className="mt-3 text-xs text-slate-600 space-y-1">
                  <p>
                    <strong className="text-slate-700">When:</strong>{' '}
                    {new Date(iv.interviewDateTime).toLocaleString()}
                  </p>
                  <p>
                    <strong className="text-slate-700">Type:</strong> {formatEnumLabel(iv.interviewType)}
                  </p>
                  {iv.locationOrUrl && (
                    <p className="truncate">
                      <strong className="text-slate-700">Location / Link:</strong>{' '}
                      {iv.locationOrUrl.startsWith('http') ? (
                        <a
                          href={iv.locationOrUrl}
                          target="_blank"
                          rel="noreferrer"
                          className="text-indigo-600 hover:underline inline-flex items-center gap-1"
                        >
                          Open meeting <ExternalLink className="w-3 h-3" />
                        </a>
                      ) : (
                        iv.locationOrUrl
                      )}
                    </p>
                  )}
                </div>

                {iv.preparationNotes && (
                  <p className="mt-3 text-xs text-slate-600 bg-slate-50 rounded-lg p-2.5 border border-slate-100">
                    <span className="font-semibold text-slate-700">Prep: </span>
                    {iv.preparationNotes}
                  </p>
                )}
                {iv.feedback && (
                  <p className="mt-2 text-xs text-slate-600 bg-emerald-50/50 rounded-lg p-2.5 border border-emerald-100">
                    <span className="font-semibold text-emerald-800">Feedback: </span>
                    {iv.feedback}
                  </p>
                )}
              </div>

              <div className="flex items-center justify-end gap-2 pt-3 border-t border-slate-100">
                <button onClick={() => openEdit(iv)} className="btn-secondary text-xs py-1.5 px-3">
                  <Pencil className="w-3.5 h-3.5" /> Edit
                </button>
                <button
                  onClick={() => setDeleteTarget(iv)}
                  className="p-1.5 rounded-lg text-slate-500 hover:bg-rose-50 hover:text-rose-600"
                  title="Delete"
                >
                  <Trash2 className="w-4 h-4" />
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      {modalOpen && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/40 p-4 overflow-y-auto">
          <form onSubmit={handleSave} className="card max-w-lg w-full p-6 space-y-4 my-8">
            <div className="flex items-center justify-between">
              <h3 className="text-base font-semibold text-slate-900">
                {editingId ? 'Update Interview' : 'Schedule Interview'}
              </h3>
              <button type="button" onClick={() => setModalOpen(false)} className="text-slate-400 hover:text-slate-600">
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div className="sm:col-span-2">
                <label className="label-text">Job Application *</label>
                <select
                  required
                  value={form.jobApplicationId}
                  onChange={(e) => setForm((p) => ({ ...p, jobApplicationId: e.target.value }))}
                  className="input-field"
                >
                  <option value="">Select application</option>
                  {applications.map((a) => (
                    <option key={a.id} value={a.id}>
                      {a.companyName} — {a.jobTitle}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="label-text">Round *</label>
                <input
                  type="text"
                  required
                  value={form.interviewRound}
                  onChange={(e) => setForm((p) => ({ ...p, interviewRound: e.target.value }))}
                  className="input-field"
                  placeholder="e.g. Round 1 - Technical"
                />
              </div>

              <div>
                <label className="label-text">Interview Type *</label>
                <select
                  value={form.interviewType}
                  onChange={(e) => setForm((p) => ({ ...p, interviewType: e.target.value }))}
                  className="input-field"
                >
                  {INTERVIEW_TYPES.map((t) => (
                    <option key={t.value} value={t.value}>
                      {t.label}
                    </option>
                  ))}
                </select>
              </div>

              <div>
                <label className="label-text">Date &amp; Time *</label>
                <input
                  type="datetime-local"
                  required
                  value={form.interviewDateTime}
                  onChange={(e) => setForm((p) => ({ ...p, interviewDateTime: e.target.value }))}
                  className="input-field"
                />
              </div>

              <div>
                <label className="label-text">Result</label>
                <select
                  value={form.result}
                  onChange={(e) => setForm((p) => ({ ...p, result: e.target.value }))}
                  className="input-field"
                >
                  {INTERVIEW_RESULTS.map((r) => (
                    <option key={r.value} value={r.value}>
                      {r.label}
                    </option>
                  ))}
                </select>
              </div>

              <div className="sm:col-span-2">
                <label className="label-text">Location or Meeting URL</label>
                <input
                  type="text"
                  value={form.locationOrUrl}
                  onChange={(e) => setForm((p) => ({ ...p, locationOrUrl: e.target.value }))}
                  className="input-field"
                  placeholder="https://meet.google.com/..."
                />
              </div>

              <div className="sm:col-span-2">
                <label className="label-text">Preparation Notes</label>
                <textarea
                  rows={2}
                  value={form.preparationNotes}
                  onChange={(e) => setForm((p) => ({ ...p, preparationNotes: e.target.value }))}
                  className="input-field"
                />
              </div>

              <div className="sm:col-span-2">
                <label className="label-text">Interview Feedback</label>
                <textarea
                  rows={2}
                  value={form.feedback}
                  onChange={(e) => setForm((p) => ({ ...p, feedback: e.target.value }))}
                  className="input-field"
                />
              </div>
            </div>

            <div className="flex justify-end gap-3 pt-2">
              <button type="button" onClick={() => setModalOpen(false)} className="btn-secondary">
                Cancel
              </button>
              <button type="submit" disabled={saving} className="btn-primary">
                {saving ? 'Saving...' : editingId ? 'Update' : 'Schedule'}
              </button>
            </div>
          </form>
        </div>
      )}

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Delete interview"
        message={`Delete "${deleteTarget?.interviewRound}" with ${deleteTarget?.companyName}?`}
        loading={deleting}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
