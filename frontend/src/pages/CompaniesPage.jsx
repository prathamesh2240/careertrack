import { useEffect, useState, useCallback } from 'react';
import {
  Plus,
  Search,
  Building2,
  Globe,
  MapPin,
  Mail,
  Phone,
  Pencil,
  Trash2,
  X,
} from 'lucide-react';
import { companiesApi } from '../api/services';
import { extractErrorMessage } from '../api/client';
import { useToast } from '../context/ToastContext';
import EmptyState from '../components/EmptyState';
import ConfirmDialog from '../components/ConfirmDialog';

const EMPTY_COMPANY = {
  name: '',
  website: '',
  industry: '',
  location: '',
  hrContactName: '',
  hrContactEmail: '',
  hrContactPhone: '',
  notes: '',
};

export default function CompaniesPage() {
  const { showToast } = useToast();
  const [companies, setCompanies] = useState([]);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(true);

  const [modalOpen, setModalOpen] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(EMPTY_COMPANY);
  const [saving, setSaving] = useState(false);

  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  const fetchCompanies = useCallback(async () => {
    setLoading(true);
    try {
      const data = await companiesApi.getAll({ size: 50, search: search || undefined });
      setCompanies(data.content || []);
    } catch (err) {
      showToast(extractErrorMessage(err, 'Failed to load companies'), 'error');
    } finally {
      setLoading(false);
    }
  }, [search, showToast]);

  useEffect(() => {
    const timer = setTimeout(fetchCompanies, 250);
    return () => clearTimeout(timer);
  }, [fetchCompanies]);

  const openCreate = () => {
    setEditingId(null);
    setForm(EMPTY_COMPANY);
    setModalOpen(true);
  };

  const openEdit = (company) => {
    setEditingId(company.id);
    setForm({
      name: company.name || '',
      website: company.website || '',
      industry: company.industry || '',
      location: company.location || '',
      hrContactName: company.hrContactName || '',
      hrContactEmail: company.hrContactEmail || '',
      hrContactPhone: company.hrContactPhone || '',
      notes: company.notes || '',
    });
    setModalOpen(true);
  };

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      if (editingId) {
        await companiesApi.update(editingId, form);
        showToast('Company updated');
      } else {
        await companiesApi.create(form);
        showToast('Company added');
      }
      setModalOpen(false);
      fetchCompanies();
    } catch (err) {
      showToast(extractErrorMessage(err, 'Failed to save company'), 'error');
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async () => {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      await companiesApi.remove(deleteTarget.id);
      showToast('Company removed');
      setDeleteTarget(null);
      fetchCompanies();
    } catch (err) {
      showToast(extractErrorMessage(err, 'Failed to delete company'), 'error');
    } finally {
      setDeleting(false);
    }
  };

  return (
    <div className="space-y-5">
      <div className="card p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div className="relative flex-1 max-w-sm">
          <Search className="w-4 h-4 text-slate-400 absolute left-3 top-2.5" />
          <input
            type="text"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            placeholder="Search company, industry, location..."
            className="input-field pl-9"
          />
        </div>
        <button onClick={openCreate} className="btn-primary">
          <Plus className="w-4 h-4" /> Add Company
        </button>
      </div>

      {loading ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4 animate-pulse">
          {[...Array(3)].map((_, i) => (
            <div key={i} className="card h-48 bg-slate-100" />
          ))}
        </div>
      ) : companies.length === 0 ? (
        <EmptyState
          icon={Building2}
          title="No companies saved"
          description="Save target companies, HR contacts, and research notes to associate with your applications."
          action={
            <button onClick={openCreate} className="btn-primary">
              <Plus className="w-4 h-4" /> Add Company
            </button>
          }
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {companies.map((c) => (
            <div key={c.id} className="card p-5 flex flex-col justify-between gap-4">
              <div>
                <div className="flex items-start justify-between gap-2">
                  <div>
                    <h3 className="font-semibold text-slate-900 text-base">{c.name}</h3>
                    {c.industry && <p className="text-xs font-medium text-indigo-600">{c.industry}</p>}
                  </div>
                  <span className="text-xs px-2 py-0.5 rounded-full bg-slate-100 text-slate-700 font-medium">
                    {c.applicationCount} {c.applicationCount === 1 ? 'app' : 'apps'}
                  </span>
                </div>

                <div className="mt-3 space-y-1.5 text-xs text-slate-600">
                  {c.location && (
                    <p className="flex items-center gap-1.5">
                      <MapPin className="w-3.5 h-3.5 text-slate-400" /> {c.location}
                    </p>
                  )}
                  {c.website && (
                    <p className="flex items-center gap-1.5 truncate">
                      <Globe className="w-3.5 h-3.5 text-slate-400 shrink-0" />
                      <a href={c.website} target="_blank" rel="noreferrer" className="text-indigo-600 hover:underline truncate">
                        {c.website}
                      </a>
                    </p>
                  )}
                  {(c.hrContactName || c.hrContactEmail || c.hrContactPhone) && (
                    <div className="pt-2 mt-2 border-t border-slate-100 space-y-1">
                      <p className="font-semibold text-slate-700">HR Contact: {c.hrContactName || '—'}</p>
                      {c.hrContactEmail && (
                        <p className="flex items-center gap-1.5">
                          <Mail className="w-3.5 h-3.5 text-slate-400" /> {c.hrContactEmail}
                        </p>
                      )}
                      {c.hrContactPhone && (
                        <p className="flex items-center gap-1.5">
                          <Phone className="w-3.5 h-3.5 text-slate-400" /> {c.hrContactPhone}
                        </p>
                      )}
                    </div>
                  )}
                </div>

                {c.notes && (
                  <p className="mt-3 text-xs text-slate-600 bg-slate-50 p-2.5 rounded-lg border border-slate-100 line-clamp-3">
                    {c.notes}
                  </p>
                )}
              </div>

              <div className="flex items-center justify-end gap-2 pt-3 border-t border-slate-100">
                <button onClick={() => openEdit(c)} className="btn-secondary text-xs py-1.5 px-3">
                  <Pencil className="w-3.5 h-3.5" /> Edit
                </button>
                <button
                  onClick={() => setDeleteTarget(c)}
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
                {editingId ? 'Edit Company' : 'Add Company'}
              </h3>
              <button type="button" onClick={() => setModalOpen(false)} className="text-slate-400 hover:text-slate-600">
                <X className="w-5 h-5" />
              </button>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
              <div className="sm:col-span-2">
                <label className="label-text">Company Name *</label>
                <input
                  type="text"
                  required
                  value={form.name}
                  onChange={(e) => setForm((p) => ({ ...p, name: e.target.value }))}
                  className="input-field"
                  placeholder="e.g. Atlassian"
                />
              </div>
              <div>
                <label className="label-text">Industry</label>
                <input
                  type="text"
                  value={form.industry}
                  onChange={(e) => setForm((p) => ({ ...p, industry: e.target.value }))}
                  className="input-field"
                  placeholder="e.g. Developer Tools"
                />
              </div>
              <div>
                <label className="label-text">Location</label>
                <input
                  type="text"
                  value={form.location}
                  onChange={(e) => setForm((p) => ({ ...p, location: e.target.value }))}
                  className="input-field"
                  placeholder="e.g. Bengaluru / Remote"
                />
              </div>
              <div className="sm:col-span-2">
                <label className="label-text">Website</label>
                <input
                  type="url"
                  value={form.website}
                  onChange={(e) => setForm((p) => ({ ...p, website: e.target.value }))}
                  className="input-field"
                  placeholder="https://company.com"
                />
              </div>
              <div>
                <label className="label-text">HR Contact Name</label>
                <input
                  type="text"
                  value={form.hrContactName}
                  onChange={(e) => setForm((p) => ({ ...p, hrContactName: e.target.value }))}
                  className="input-field"
                />
              </div>
              <div>
                <label className="label-text">HR Contact Phone</label>
                <input
                  type="text"
                  value={form.hrContactPhone}
                  onChange={(e) => setForm((p) => ({ ...p, hrContactPhone: e.target.value }))}
                  className="input-field"
                />
              </div>
              <div className="sm:col-span-2">
                <label className="label-text">HR Contact Email</label>
                <input
                  type="email"
                  value={form.hrContactEmail}
                  onChange={(e) => setForm((p) => ({ ...p, hrContactEmail: e.target.value }))}
                  className="input-field"
                />
              </div>
              <div className="sm:col-span-2">
                <label className="label-text">Notes</label>
                <textarea
                  rows={3}
                  value={form.notes}
                  onChange={(e) => setForm((p) => ({ ...p, notes: e.target.value }))}
                  className="input-field"
                  placeholder="Culture notes, tech stack, interview format..."
                />
              </div>
            </div>

            <div className="flex justify-end gap-3 pt-2">
              <button type="button" onClick={() => setModalOpen(false)} className="btn-secondary">
                Cancel
              </button>
              <button type="submit" disabled={saving} className="btn-primary">
                {saving ? 'Saving...' : editingId ? 'Save Changes' : 'Add Company'}
              </button>
            </div>
          </form>
        </div>
      )}

      <ConfirmDialog
        open={Boolean(deleteTarget)}
        title="Delete company"
        message={`Delete "${deleteTarget?.name}"? Existing job applications will remain intact.`}
        loading={deleting}
        onConfirm={handleDelete}
        onCancel={() => setDeleteTarget(null)}
      />
    </div>
  );
}
