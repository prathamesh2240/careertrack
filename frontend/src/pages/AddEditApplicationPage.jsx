import { useEffect, useState } from 'react';
import { useNavigate, useParams, Link } from 'react-router-dom';
import { ArrowLeft, Save } from 'lucide-react';
import { applicationsApi, companiesApi } from '../api/services';
import { extractErrorMessage } from '../api/client';
import { useToast } from '../context/ToastContext';
import { APPLICATION_STATUSES, EMPLOYMENT_TYPES, JOB_TYPES } from '../utils/constants';

const INITIAL_FORM = {
  companyId: '',
  companyName: '',
  jobTitle: '',
  jobDescription: '',
  jobLocation: '',
  jobType: 'HYBRID',
  employmentType: 'FULL_TIME',
  salaryRange: '',
  jobUrl: '',
  appliedDate: new Date().toISOString().split('T')[0],
  applicationDeadline: '',
  status: 'APPLIED',
  notes: '',
};

export default function AddEditApplicationPage() {
  const { id } = useParams();
  const isEdit = Boolean(id);
  const navigate = useNavigate();
  const { showToast } = useToast();

  const [form, setForm] = useState(INITIAL_FORM);
  const [companies, setCompanies] = useState([]);
  const [loading, setLoading] = useState(isEdit);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    companiesApi
      .getAllSimple()
      .then(setCompanies)
      .catch(() => {});
  }, []);

  useEffect(() => {
    if (!isEdit) return;
    setLoading(true);
    applicationsApi
      .getById(id)
      .then((app) => {
        setForm({
          companyId: app.companyId ? String(app.companyId) : '',
          companyName: app.companyName || '',
          jobTitle: app.jobTitle || '',
          jobDescription: app.jobDescription || '',
          jobLocation: app.jobLocation || '',
          jobType: app.jobType || '',
          employmentType: app.employmentType || '',
          salaryRange: app.salaryRange || '',
          jobUrl: app.jobUrl || '',
          appliedDate: app.appliedDate || '',
          applicationDeadline: app.applicationDeadline || '',
          status: app.status || 'APPLIED',
          notes: app.notes || '',
        });
      })
      .catch((err) => {
        showToast(extractErrorMessage(err, 'Failed to load application'), 'error');
        navigate('/applications');
      })
      .finally(() => setLoading(false));
  }, [id, isEdit, navigate, showToast]);

  const handleCompanySelect = (e) => {
    const selectedId = e.target.value;
    const matched = companies.find((c) => String(c.id) === selectedId);
    setForm((prev) => ({
      ...prev,
      companyId: selectedId,
      companyName: matched ? matched.name : prev.companyName,
      jobLocation: matched && !prev.jobLocation && matched.location ? matched.location : prev.jobLocation,
    }));
  };

  const handleChange = (field) => (e) => {
    setForm((prev) => ({ ...prev, [field]: e.target.value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const payload = {
        companyId: form.companyId ? Number(form.companyId) : null,
        companyName: form.companyName,
        jobTitle: form.jobTitle,
        jobDescription: form.jobDescription || null,
        jobLocation: form.jobLocation || null,
        jobType: form.jobType || null,
        employmentType: form.employmentType || null,
        salaryRange: form.salaryRange || null,
        jobUrl: form.jobUrl || null,
        appliedDate: form.appliedDate || null,
        applicationDeadline: form.applicationDeadline || null,
        status: form.status,
        notes: form.notes || null,
      };
      if (isEdit) {
        await applicationsApi.update(id, payload);
        showToast('Application updated successfully');
        navigate(`/applications/${id}`);
      } else {
        const created = await applicationsApi.create(payload);
        showToast('Application created successfully');
        navigate(`/applications/${created.id}`);
      }
    } catch (err) {
      showToast(extractErrorMessage(err, 'Failed to save application'), 'error');
    } finally {
      setSaving(false);
    }
  };

  if (loading) {
    return <div className="card p-8 animate-pulse h-96 bg-slate-100" />;
  }

  return (
    <div className="max-w-3xl mx-auto space-y-5">
      <div className="flex items-center justify-between">
        <Link
          to={isEdit ? `/applications/${id}` : '/applications'}
          className="inline-flex items-center gap-1.5 text-sm font-medium text-slate-600 hover:text-slate-900"
        >
          <ArrowLeft className="w-4 h-4" /> Back
        </Link>
        <h2 className="text-lg font-semibold text-slate-900">
          {isEdit ? 'Edit Job Application' : 'Add Job Application'}
        </h2>
      </div>

      <form onSubmit={handleSubmit} className="card p-6 space-y-5">
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label className="label-text">Link Saved Company (Optional)</label>
            <select value={form.companyId} onChange={handleCompanySelect} className="input-field">
              <option value="">-- Enter company manually --</option>
              {companies.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="label-text">Company Name *</label>
            <input
              type="text"
              required
              value={form.companyName}
              onChange={handleChange('companyName')}
              className="input-field"
              placeholder="e.g. Stripe"
            />
          </div>

          <div>
            <label className="label-text">Job Title *</label>
            <input
              type="text"
              required
              value={form.jobTitle}
              onChange={handleChange('jobTitle')}
              className="input-field"
              placeholder="e.g. Software Engineer - New Grad"
            />
          </div>

          <div>
            <label className="label-text">Status *</label>
            <select required value={form.status} onChange={handleChange('status')} className="input-field">
              {APPLICATION_STATUSES.map((s) => (
                <option key={s.value} value={s.value}>
                  {s.label}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="label-text">Job Location</label>
            <input
              type="text"
              value={form.jobLocation}
              onChange={handleChange('jobLocation')}
              className="input-field"
              placeholder="e.g. Bengaluru, India"
            />
          </div>

          <div>
            <label className="label-text">Work Mode</label>
            <select value={form.jobType} onChange={handleChange('jobType')} className="input-field">
              <option value="">Select work mode</option>
              {JOB_TYPES.map((t) => (
                <option key={t.value} value={t.value}>
                  {t.label}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="label-text">Employment Type</label>
            <select
              value={form.employmentType}
              onChange={handleChange('employmentType')}
              className="input-field"
            >
              <option value="">Select employment type</option>
              {EMPLOYMENT_TYPES.map((t) => (
                <option key={t.value} value={t.value}>
                  {t.label}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label className="label-text">Salary / Compensation Range</label>
            <input
              type="text"
              value={form.salaryRange}
              onChange={handleChange('salaryRange')}
              className="input-field"
              placeholder="e.g. 18 - 24 LPA"
            />
          </div>

          <div>
            <label className="label-text">Applied Date</label>
            <input
              type="date"
              value={form.appliedDate}
              onChange={handleChange('appliedDate')}
              className="input-field"
            />
          </div>

          <div>
            <label className="label-text">Application Deadline</label>
            <input
              type="date"
              value={form.applicationDeadline}
              onChange={handleChange('applicationDeadline')}
              className="input-field"
            />
          </div>
        </div>

        <div>
          <label className="label-text">Job Posting URL</label>
          <input
            type="url"
            value={form.jobUrl}
            onChange={handleChange('jobUrl')}
            className="input-field"
            placeholder="https://careers.company.com/jobs/123"
          />
        </div>

        <div>
          <label className="label-text">Job Description</label>
          <textarea
            rows={4}
            value={form.jobDescription}
            onChange={handleChange('jobDescription')}
            className="input-field"
            placeholder="Paste job requirements or tech stack (also powers the JD Skill Match Analyzer)..."
          />
        </div>

        <div>
          <label className="label-text">Personal Notes</label>
          <textarea
            rows={3}
            value={form.notes}
            onChange={handleChange('notes')}
            className="input-field"
            placeholder="Referral details, follow-up reminders, resume version used..."
          />
        </div>

        <div className="flex items-center justify-end gap-3 pt-2 border-t border-slate-100">
          <Link to={isEdit ? `/applications/${id}` : '/applications'} className="btn-secondary">
            Cancel
          </Link>
          <button type="submit" disabled={saving} className="btn-primary">
            <Save className="w-4 h-4" />
            {saving ? 'Saving...' : isEdit ? 'Save Changes' : 'Create Application'}
          </button>
        </div>
      </form>
    </div>
  );
}
