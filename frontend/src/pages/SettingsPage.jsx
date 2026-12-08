import { useState } from 'react';
import { Sparkles, Download, LogOut, CheckCircle2, AlertCircle } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { analyzerApi, applicationsApi } from '../api/services';
import { extractErrorMessage } from '../api/client';

export default function SettingsPage() {
  const { user, logout } = useAuth();
  const { showToast } = useToast();

  const [jdText, setJdText] = useState('');
  const [analyzing, setAnalyzing] = useState(false);
  const [result, setResult] = useState(null);
  const [exporting, setExporting] = useState(false);

  const handleAnalyze = async (e) => {
    e.preventDefault();
    if (!jdText.trim()) return;
    setAnalyzing(true);
    try {
      const data = await analyzerApi.analyze(jdText);
      setResult(data);
    } catch (err) {
      showToast(extractErrorMessage(err, 'Failed to analyze job description'), 'error');
    } finally {
      setAnalyzing(false);
    }
  };

  const handleExportCsv = async () => {
    setExporting(true);
    try {
      const page = await applicationsApi.getAll({ page: 0, size: 100 });
      const rows = page.content || [];
      const header = ['ID', 'Company', 'Job Title', 'Status', 'Applied Date', 'Location', 'Salary Range'];
      const csvLines = [
        header.join(','),
        ...rows.map((r) =>
          [
            r.id,
            `"${(r.companyName || '').replace(/"/g, '""')}"`,
            `"${(r.jobTitle || '').replace(/"/g, '""')}"`,
            r.status,
            r.appliedDate || '',
            `"${(r.jobLocation || '').replace(/"/g, '""')}"`,
            `"${(r.salaryRange || '').replace(/"/g, '""')}"`,
          ].join(',')
        ),
      ];
      const blob = new Blob([csvLines.join('\n')], { type: 'text/csv;charset=utf-8;' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = `careertrack-applications-${new Date().toISOString().split('T')[0]}.csv`;
      a.click();
      URL.revokeObjectURL(url);
      showToast(`Exported ${rows.length} applications`);
    } catch (err) {
      showToast(extractErrorMessage(err, 'Export failed'), 'error');
    } finally {
      setExporting(false);
    }
  };

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      {/* Account Summary */}
      <div className="card p-6 space-y-4">
        <h2 className="text-base font-semibold text-slate-900">Account &amp; Workspace</h2>
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-sm">
          <div className="p-3.5 rounded-lg bg-slate-50 border border-slate-200/70">
            <p className="text-xs text-slate-500">Signed in as</p>
            <p className="font-semibold text-slate-900 mt-0.5">{user?.fullName}</p>
            <p className="text-xs text-slate-500">{user?.email}</p>
          </div>
          <div className="p-3.5 rounded-lg bg-slate-50 border border-slate-200/70">
            <p className="text-xs text-slate-500">Authentication</p>
            <p className="font-semibold text-slate-900 mt-0.5">JWT Bearer Token</p>
            <p className="text-xs text-slate-500">User-isolated PostgreSQL storage</p>
          </div>
        </div>
        <div className="flex flex-wrap gap-3 pt-2">
          <button onClick={handleExportCsv} disabled={exporting} className="btn-secondary">
            <Download className="w-4 h-4" />
            {exporting ? 'Exporting...' : 'Export Applications (CSV)'}
          </button>
          <button onClick={logout} className="btn-danger">
            <LogOut className="w-4 h-4" />
            Sign Out
          </button>
        </div>
      </div>

      {/* Standalone JD Skill Analyzer */}
      <div className="card p-6 space-y-4">
        <div>
          <h2 className="text-base font-semibold text-slate-900 flex items-center gap-2">
            <Sparkles className="w-4 h-4 text-indigo-600" />
            Job Description Skill Match Analyzer
          </h2>
          <p className="text-xs text-slate-500 mt-1">
            Paste any job description to extract technical skills and compare them against your saved profile skills.
          </p>
        </div>

        <form onSubmit={handleAnalyze} className="space-y-3">
          <textarea
            rows={5}
            required
            value={jdText}
            onChange={(e) => setJdText(e.target.value)}
            className="input-field"
            placeholder="Paste job description here (e.g. Looking for Java, Spring Boot, PostgreSQL, React, Docker, AWS...)"
          />
          <button type="submit" disabled={analyzing} className="btn-primary">
            <Sparkles className="w-4 h-4" />
            {analyzing ? 'Analyzing...' : 'Analyze Skill Match'}
          </button>
        </form>

        {result && (
          <div className="rounded-xl border border-indigo-200 bg-indigo-50/40 p-4 space-y-3">
            <div className="flex items-center justify-between">
              <span className="text-sm font-semibold text-slate-900">
                Extracted Skills: {result.extractedSkills.length}
              </span>
              <span className="text-base font-bold text-indigo-700">
                {result.matchPercentage}% Profile Match
              </span>
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-xs">
              <div>
                <p className="font-semibold text-emerald-700 flex items-center gap-1 mb-1.5">
                  <CheckCircle2 className="w-3.5 h-3.5" /> Matched ({result.matchedSkills.length})
                </p>
                <div className="flex flex-wrap gap-1.5">
                  {result.matchedSkills.length ? (
                    result.matchedSkills.map((s) => (
                      <span key={s} className="px-2 py-0.5 rounded bg-emerald-100 text-emerald-800 font-medium">
                        {s}
                      </span>
                    ))
                  ) : (
                    <span className="text-slate-500">None matched</span>
                  )}
                </div>
              </div>
              <div>
                <p className="font-semibold text-amber-700 flex items-center gap-1 mb-1.5">
                  <AlertCircle className="w-3.5 h-3.5" /> Missing ({result.missingSkills.length})
                </p>
                <div className="flex flex-wrap gap-1.5">
                  {result.missingSkills.length ? (
                    result.missingSkills.map((s) => (
                      <span key={s} className="px-2 py-0.5 rounded bg-amber-100 text-amber-800 font-medium">
                        {s}
                      </span>
                    ))
                  ) : (
                    <span className="text-slate-500">All detected skills matched!</span>
                  )}
                </div>
              </div>
            </div>
            <p className="text-[11px] text-slate-500">{result.methodologyNote}</p>
          </div>
        )}
      </div>
    </div>
  );
}
