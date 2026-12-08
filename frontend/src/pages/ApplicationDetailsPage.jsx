import { useEffect, useState, useCallback } from 'react';
import { useParams, useNavigate, Link } from 'react-router-dom';
import {
  ArrowLeft,
  Pencil,
  Trash2,
  ExternalLink,
  MapPin,
  Calendar,
  DollarSign,
  Plus,
  Sparkles,
  CheckCircle2,
  AlertCircle,
} from 'lucide-react';
import { applicationsApi, interviewsApi, analyzerApi } from '../api/services';
import { extractErrorMessage } from '../api/client';
import { useToast } from '../context/ToastContext';
import { formatEnumLabel, INTERVIEW_TYPES } from '../utils/constants';
import { ApplicationStatusBadge, InterviewResultBadge } from '../components/StatusBadge';
import ConfirmDialog from '../components/ConfirmDialog';

export default function ApplicationDetailsPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { showToast } = useToast();

  const [app, setApp] = useState(null);
  const [interviews, setInterviews] = useState([]);
  const [loading, setLoading] = useState(true);
  const [confirmDelete, setConfirmDelete] = useState(false);
  const [deleting, setDeleting] = useState(false);

  // JD Analyzer state
  const [analysis, setAnalysis] = useState(null);
  const [analyzing, setAnalyzing] = useState(false);

  // Quick Schedule Interview modal
  const [showInterviewModal, setShowInterviewModal] = useState(false);
  const [ivForm, setIvForm] = useState({
    interviewDateTime: '',
    interviewRound: '',
    interviewType: 'TECHNICAL',
    locationOrUrl: '',
    preparationNotes: '',
  });
  const [savingIv, setSavingIv] = useState(false);

  const loadData = useCallback(async () => {
    setLoading(true);
    try {
      const [appData, ivPage] = await Promise.all([
        applicationsApi.getById(id),
        interviewsApi.getAll({ applicationId: id, size: 50 }),
      ]);
      setApp(appData);
      setInterviews(ivPage.content || []);
    } catch (err) {
      showToast(extractErrorMessage(err, 'Application not found'), 'error');
      navigate('/applications');
    } finally {
      setLoading(false);
    }
  }, [id, navigate, showToast]);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const handleDeleteApp = async () => {
    setDeleting(true);
    try {
      await applicationsApi.remove(id);
      showToast('Application deleted');
      navigate('/applications');
    } catch (err) {
      showToast(extractErrorMessage(err, 'Failed to delete application'), 'error');
      setDeleting(false);
    }
  };

  const handleAnalyzeJd = async () => {
    if (!app?.jobDescription) return;
    setAnalyzing(true);
    try {
      const result = await analyzerApi.analyze(app.jobDescription);
      setAnalysis(result);
    } catch (err) {
      showToast(extractErrorMessage(err, 'Failed to analyze job description'), 'error');
    } finally {
      setAnalyzing(false);
    }
  };

  const handleScheduleInterview = async (e) => {
    e.preventDefault();
    setSavingIv(true);
    try {
      await interviewsApi.create({
        jobApplicationId: Number(id),
        interviewDateTime: new Date(ivForm.interviewDateTime).toISOString(),
        interviewRound: ivForm.interviewRound,
        interviewType: ivForm.interviewType,
        locationOrUrl: ivForm.locationOrUrl || null,
        preparationNotes: ivForm.preparationNotes || null,
      });
      showToast('Interview scheduled');
      setShowInterviewModal(false);
      setIvForm({
        interviewDateTime: '',
        interviewRound: '',
        interviewType: 'TECHNICAL',
        locationOrUrl: '',
        preparationNotes: '',
      });
      loadData();
    } catch (err) {
      showToast(extractErrorMessage(err, 'Failed to schedule interview'), 'error');
    } finally {
      setSavingIv(false);
    }
  };

  if (loading || !app) {
    return <div className="card p-8 animate-pulse h-80 bg-slate-100" />;
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <Link
          to="/applications"
          className="inline-flex items-center gap-1.5 text-sm font-medium text-slate-600 hover:text-slate-900"
        >
          <ArrowLeft className="w-4 h-4" /> All Applications
        </Link>

        <div className="flex items-center gap-2">
          <Link to={`/applications/${id}/edit`} className="btn-secondary">
            <Pencil className="w-4 h-4" /> Edit
          </Link>
          <button onClick={() => setConfirmDelete(true)} className="btn-danger">
            <Trash2 className="w-4 h-4" /> Delete
          </button>
        </div>
      </div>

      {/* Main Details Card */}
      <div className="card p-6">
        <div className="flex flex-wrap items-start justify-between gap-4">
          <div>
            <div className="flex items-center gap-3 flex-wrap">
              <h2 className="text-xl font-bold text-slate-900">{app.jobTitle}</h2>
              <ApplicationStatusBadge status={app.status} />
            </div>
            <p className="text-base font-medium text-indigo-600 mt-1">{app.companyName}</p>
          </div>
          {app.jobUrl && (
            <a
              href={app.jobUrl}
              target="_blank"
              rel="noreferrer"
              className="btn-secondary text-xs"
            >
              View Job Posting <ExternalLink className="w-3.5 h-3.5" />
            </a>
          )}
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mt-6 pt-5 border-t border-slate-100 text-sm">
          <div className="flex items-center gap-2 text-slate-600">
            <MapPin className="w-4 h-4 text-slate-400 shrink-0" />
            <span>
              {app.jobLocation || 'Location not specified'}
              {app.jobType ? ` (${formatEnumLabel(app.jobType)})` : ''}
            </span>
          </div>
          <div className="flex items-center gap-2 text-slate-600">
            <DollarSign className="w-4 h-4 text-slate-400 shrink-0" />
            <span>{app.salaryRange || 'Compensation not specified'}</span>
          </div>
          <div className="flex items-center gap-2 text-slate-600">
            <Calendar className="w-4 h-4 text-slate-400 shrink-0" />
            <span>Applied: {app.appliedDate || '—'}</span>
          </div>
          <div className="flex items-center gap-2 text-slate-600">
            <Calendar className="w-4 h-4 text-slate-400 shrink-0" />
            <span>Deadline: {app.applicationDeadline || '—'}</span>
          </div>
        </div>

        {app.jobDescription && (
          <div className="mt-6 pt-5 border-t border-slate-100">
            <div className="flex items-center justify-between gap-3 mb-2">
              <h3 className="text-sm font-semibold text-slate-900">Job Description</h3>
              <button
                type="button"
                onClick={handleAnalyzeJd}
                disabled={analyzing}
                className="btn-secondary text-xs py-1.5"
              >
                <Sparkles className="w-3.5 h-3.5 text-indigo-600" />
                {analyzing ? 'Analyzing...' : 'Analyze Skill Match'}
              </button>
            </div>
            <p className="text-sm text-slate-600 whitespace-pre-line leading-relaxed">
              {app.jobDescription}
            </p>
          </div>
        )}

        {analysis && (
          <div className="mt-5 rounded-xl border border-indigo-200 bg-indigo-50/50 p-4 space-y-3">
            <div className="flex items-center justify-between">
              <h4 className="text-sm font-semibold text-indigo-950">JD Skill Match Report</h4>
              <span className="text-sm font-bold text-indigo-700">
                {analysis.matchPercentage}% Match
              </span>
            </div>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-xs">
              <div>
                <p className="font-semibold text-emerald-700 flex items-center gap-1 mb-1.5">
                  <CheckCircle2 className="w-3.5 h-3.5" /> Matched Skills ({analysis.matchedSkills.length})
                </p>
                <div className="flex flex-wrap gap-1.5">
                  {analysis.matchedSkills.length ? (
                    analysis.matchedSkills.map((s) => (
                      <span key={s} className="px-2 py-0.5 rounded-md bg-emerald-100 text-emerald-800 font-medium">
                        {s}
                      </span>
                    ))
                  ) : (
                    <span className="text-slate-500">No profile skill matches yet</span>
                  )}
                </div>
              </div>
              <div>
                <p className="font-semibold text-amber-700 flex items-center gap-1 mb-1.5">
                  <AlertCircle className="w-3.5 h-3.5" /> Missing Skills ({analysis.missingSkills.length})
                </p>
                <div className="flex flex-wrap gap-1.5">
                  {analysis.missingSkills.length ? (
                    analysis.missingSkills.map((s) => (
                      <span key={s} className="px-2 py-0.5 rounded-md bg-amber-100 text-amber-800 font-medium">
                        {s}
                      </span>
                    ))
                  ) : (
                    <span className="text-slate-500">None missing!</span>
                  )}
                </div>
              </div>
            </div>
            <p className="text-[11px] text-slate-500">{analysis.methodologyNote}</p>
          </div>
        )}

        {app.notes && (
          <div className="mt-6 pt-5 border-t border-slate-100">
            <h3 className="text-sm font-semibold text-slate-900 mb-2">Notes</h3>
            <p className="text-sm text-slate-600 whitespace-pre-line">{app.notes}</p>
          </div>
        )}
      </div>

      {/* Linked Interviews */}
      <div className="card p-6">
        <div className="flex items-center justify-between mb-4">
          <div>
            <h3 className="text-base font-semibold text-slate-900">
              Interviews ({interviews.length})
            </h3>
            <p className="text-xs text-slate-500">Schedule and track interview rounds for this role</p>
          </div>
          <button onClick={() => setShowInterviewModal(true)} className="btn-primary text-xs">
            <Plus className="w-4 h-4" /> Schedule Interview
          </button>
        </div>

        {interviews.length === 0 ? (
          <p className="text-sm text-slate-500 py-4">No interviews scheduled for this application yet.</p>
        ) : (
          <div className="space-y-3">
            {interviews.map((iv) => (
              <div
                key={iv.id}
                className="rounded-lg border border-slate-200 p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
              >
                <div>
                  <div className="flex items-center gap-2 flex-wrap">
                    <span className="font-semibold text-sm text-slate-900">{iv.interviewRound}</span>
                    <InterviewResultBadge result={iv.result} />
                  </div>
                  <p className="text-xs text-slate-500 mt-1">
                    {new Date(iv.interviewDateTime).toLocaleString()} · {formatEnumLabel(iv.interviewType)}
                  </p>
                  {iv.preparationNotes && (
                    <p className="text-xs text-slate-600 mt-1.5">{iv.preparationNotes}</p>
                  )}
                </div>
                {iv.locationOrUrl && (
                  <a
                    href={iv.locationOrUrl.startsWith('http') ? iv.locationOrUrl : undefined}
                    target="_blank"
                    rel="noreferrer"
                    className="text-xs font-medium text-indigo-600 hover:underline shrink-0"
                  >
                    {iv.locationOrUrl.startsWith('http') ? 'Join Meeting' : iv.locationOrUrl}
                  </a>
                )}
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Quick Schedule Modal */}
      {showInterviewModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/40 p-4">
          <form onSubmit={handleScheduleInterview} className="card max-w-lg w-full p-6 space-y-4">
            <h3 className="text-base font-semibold text-slate-900">
              Schedule Interview — {app.companyName}
            </h3>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div>
                <label className="label-text">Round *</label>
                <input
                  type="text"
                  required
                  value={ivForm.interviewRound}
                  onChange={(e) => setIvForm((p) => ({ ...p, interviewRound: e.target.value }))}
                  className="input-field"
                  placeholder="e.g. Technical Round 1"
                />
              </div>
              <div>
                <label className="label-text">Type *</label>
                <select
                  value={ivForm.interviewType}
                  onChange={(e) => setIvForm((p) => ({ ...p, interviewType: e.target.value }))}
                  className="input-field"
                >
                  {INTERVIEW_TYPES.map((t) => (
                    <option key={t.value} value={t.value}>
                      {t.label}
                    </option>
                  ))}
                </select>
              </div>
              <div className="sm:col-span-2">
                <label className="label-text">Date &amp; Time *</label>
                <input
                  type="datetime-local"
                  required
                  value={ivForm.interviewDateTime}
                  onChange={(e) => setIvForm((p) => ({ ...p, interviewDateTime: e.target.value }))}
                  className="input-field"
                />
              </div>
              <div className="sm:col-span-2">
                <label className="label-text">Meeting URL or Location</label>
                <input
                  type="text"
                  value={ivForm.locationOrUrl}
                  onChange={(e) => setIvForm((p) => ({ ...p, locationOrUrl: e.target.value }))}
                  className="input-field"
                  placeholder="https://meet.google.com/..."
                />
              </div>
              <div className="sm:col-span-2">
                <label className="label-text">Preparation Notes</label>
                <textarea
                  rows={3}
                  value={ivForm.preparationNotes}
                  onChange={(e) => setIvForm((p) => ({ ...p, preparationNotes: e.target.value }))}
                  className="input-field"
                  placeholder="Topics to revise..."
                />
              </div>
            </div>
            <div className="flex justify-end gap-3 pt-2">
              <button
                type="button"
                onClick={() => setShowInterviewModal(false)}
                className="btn-secondary"
              >
                Cancel
              </button>
              <button type="submit" disabled={savingIv} className="btn-primary">
                {savingIv ? 'Scheduling...' : 'Schedule'}
              </button>
            </div>
          </form>
        </div>
      )}

      <ConfirmDialog
        open={confirmDelete}
        title="Delete application"
        message={`Delete "${app.jobTitle}" at ${app.companyName}?`}
        loading={deleting}
        onConfirm={handleDeleteApp}
        onCancel={() => setConfirmDelete(false)}
      />
    </div>
  );
}
