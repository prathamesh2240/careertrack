import { useEffect, useState } from 'react';
import { Save, Plus, X, UserCircle } from 'lucide-react';
import { profileApi } from '../api/services';
import { extractErrorMessage } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';

export default function ProfilePage() {
  const { updateUserSummary } = useAuth();
  const { showToast } = useToast();

  const [form, setForm] = useState({
    fullName: '',
    email: '',
    phoneNumber: '',
    education: '',
    targetJobRole: '',
    bio: '',
    linkedinUrl: '',
    githubUrl: '',
    portfolioUrl: '',
    technicalSkills: [],
  });
  const [skillInput, setSkillInput] = useState('');
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    profileApi
      .get()
      .then((data) => {
        setForm({
          fullName: data.fullName || '',
          email: data.email || '',
          phoneNumber: data.phoneNumber || '',
          education: data.education || '',
          targetJobRole: data.targetJobRole || '',
          bio: data.bio || '',
          linkedinUrl: data.linkedinUrl || '',
          githubUrl: data.githubUrl || '',
          portfolioUrl: data.portfolioUrl || '',
          technicalSkills: data.technicalSkills || [],
        });
      })
      .catch((err) => showToast(extractErrorMessage(err, 'Failed to load profile'), 'error'))
      .finally(() => setLoading(false));
  }, [showToast]);

  const addSkill = () => {
    const trimmed = skillInput.trim();
    if (!trimmed) return;
    if (!form.technicalSkills.some((s) => s.toLowerCase() === trimmed.toLowerCase())) {
      setForm((p) => ({ ...p, technicalSkills: [...p.technicalSkills, trimmed] }));
    }
    setSkillInput('');
  };

  const removeSkill = (skill) => {
    setForm((p) => ({
      ...p,
      technicalSkills: p.technicalSkills.filter((s) => s !== skill),
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const updated = await profileApi.update(form);
      updateUserSummary({
        fullName: updated.fullName,
        email: updated.email,
        targetJobRole: updated.targetJobRole,
      });
      showToast('Profile saved successfully');
    } catch (err) {
      showToast(extractErrorMessage(err, 'Failed to save profile'), 'error');
    } finally {
      setSaving(false);
    }
  };

  if (loading) {
    return <div className="card p-8 animate-pulse h-96 bg-slate-100" />;
  }

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      <div className="card p-6 flex items-center gap-4">
        <div className="w-14 h-14 rounded-2xl bg-indigo-50 text-indigo-600 flex items-center justify-center shrink-0">
          <UserCircle className="w-8 h-8" />
        </div>
        <div>
          <h2 className="text-lg font-bold text-slate-900">{form.fullName || 'Your Profile'}</h2>
          <p className="text-sm text-slate-500">
            {form.targetJobRole || 'Set your target role and technical skills below'}
          </p>
        </div>
      </div>

      <form onSubmit={handleSubmit} className="card p-6 space-y-5">
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div>
            <label className="label-text">Full Name *</label>
            <input
              type="text"
              required
              value={form.fullName}
              onChange={(e) => setForm((p) => ({ ...p, fullName: e.target.value }))}
              className="input-field"
            />
          </div>
          <div>
            <label className="label-text">Email *</label>
            <input
              type="email"
              required
              value={form.email}
              onChange={(e) => setForm((p) => ({ ...p, email: e.target.value }))}
              className="input-field"
            />
          </div>
          <div>
            <label className="label-text">Phone Number</label>
            <input
              type="text"
              value={form.phoneNumber}
              onChange={(e) => setForm((p) => ({ ...p, phoneNumber: e.target.value }))}
              className="input-field"
              placeholder="+91 98765 43210"
            />
          </div>
          <div>
            <label className="label-text">Target Job Role</label>
            <input
              type="text"
              value={form.targetJobRole}
              onChange={(e) => setForm((p) => ({ ...p, targetJobRole: e.target.value }))}
              className="input-field"
              placeholder="e.g. Junior Full-Stack Java Developer"
            />
          </div>
        </div>

        <div>
          <label className="label-text">Education</label>
          <input
            type="text"
            value={form.education}
            onChange={(e) => setForm((p) => ({ ...p, education: e.target.value }))}
            className="input-field"
            placeholder="e.g. B.E. Computer Engineering, XYZ University (2026)"
          />
        </div>

        <div>
          <label className="label-text">Technical Skills (used for JD Skill Match Analyzer)</label>
          <div className="flex gap-2">
            <input
              type="text"
              value={skillInput}
              onChange={(e) => setSkillInput(e.target.value)}
              onKeyDown={(e) => {
                if (e.key === 'Enter') {
                  e.preventDefault();
                  addSkill();
                }
              }}
              className="input-field"
              placeholder="Type a skill (e.g. Spring Boot) and press Add"
            />
            <button type="button" onClick={addSkill} className="btn-secondary shrink-0">
              <Plus className="w-4 h-4" /> Add
            </button>
          </div>
          <div className="flex flex-wrap gap-2 mt-3">
            {form.technicalSkills.map((skill) => (
              <span
                key={skill}
                className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full text-xs font-medium bg-indigo-50 text-indigo-700 border border-indigo-200"
              >
                {skill}
                <button
                  type="button"
                  onClick={() => removeSkill(skill)}
                  className="text-indigo-500 hover:text-indigo-800"
                  aria-label={`Remove ${skill}`}
                >
                  <X className="w-3.5 h-3.5" />
                </button>
              </span>
            ))}
          </div>
        </div>

        <div>
          <label className="label-text">Bio / Summary</label>
          <textarea
            rows={3}
            value={form.bio}
            onChange={(e) => setForm((p) => ({ ...p, bio: e.target.value }))}
            className="input-field"
          />
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
          <div>
            <label className="label-text">LinkedIn URL</label>
            <input
              type="url"
              value={form.linkedinUrl}
              onChange={(e) => setForm((p) => ({ ...p, linkedinUrl: e.target.value }))}
              className="input-field"
              placeholder="https://linkedin.com/in/..."
            />
          </div>
          <div>
            <label className="label-text">GitHub URL</label>
            <input
              type="url"
              value={form.githubUrl}
              onChange={(e) => setForm((p) => ({ ...p, githubUrl: e.target.value }))}
              className="input-field"
              placeholder="https://github.com/..."
            />
          </div>
          <div>
            <label className="label-text">Portfolio URL</label>
            <input
              type="url"
              value={form.portfolioUrl}
              onChange={(e) => setForm((p) => ({ ...p, portfolioUrl: e.target.value }))}
              className="input-field"
              placeholder="https://..."
            />
          </div>
        </div>

        <div className="flex justify-end pt-2 border-t border-slate-100">
          <button type="submit" disabled={saving} className="btn-primary">
            <Save className="w-4 h-4" />
            {saving ? 'Saving...' : 'Save Profile'}
          </button>
        </div>
      </form>
    </div>
  );
}
