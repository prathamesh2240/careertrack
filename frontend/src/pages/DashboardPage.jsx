import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import {
  Briefcase,
  Clock,
  CalendarCheck,
  Award,
  XCircle,
  TrendingUp,
  ArrowRight,
  Plus,
} from 'lucide-react';
import {
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
  Tooltip,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Legend,
} from 'recharts';
import { dashboardApi } from '../api/services';
import { extractErrorMessage } from '../api/client';
import { getStatusMeta } from '../utils/constants';
import { ApplicationStatusBadge, InterviewResultBadge } from '../components/StatusBadge';
import EmptyState from '../components/EmptyState';

export default function DashboardPage() {
  const navigate = useNavigate();
  const [stats, setStats] = useState(null);
  const [monthly, setMonthly] = useState([]);
  const [distribution, setDistribution] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    async function load() {
      try {
        setLoading(true);
        const [statsData, monthlyData, distData] = await Promise.all([
          dashboardApi.getStats(),
          dashboardApi.getMonthlyActivity(),
          dashboardApi.getStatusDistribution(),
        ]);
        if (!active) return;
        setStats(statsData);
        setMonthly(monthlyData);
        setDistribution(distData.filter((d) => d.count > 0));
      } catch (err) {
        if (active) setError(extractErrorMessage(err, 'Failed to load dashboard data'));
      } finally {
        if (active) setLoading(false);
      }
    }
    load();
    return () => {
      active = false;
    };
  }, []);

  if (loading) {
    return (
      <div className="space-y-6 animate-pulse">
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {[...Array(6)].map((_, i) => (
            <div key={i} className="card h-28 bg-slate-100" />
          ))}
        </div>
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
          <div className="card h-80 bg-slate-100" />
          <div className="card h-80 bg-slate-100" />
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="card p-6 border-rose-200 bg-rose-50 text-rose-800 text-sm">
        {error}
      </div>
    );
  }

  const metricCards = [
    {
      label: 'Total Applications',
      value: stats?.totalApplications ?? 0,
      icon: Briefcase,
      color: 'bg-indigo-50 text-indigo-600',
    },
    {
      label: 'In Progress',
      value: stats?.inProgressApplications ?? 0,
      icon: Clock,
      color: 'bg-sky-50 text-sky-600',
    },
    {
      label: 'Interviews Scheduled',
      value: stats?.interviewsScheduled ?? 0,
      sub: `${stats?.upcomingInterviews ?? 0} upcoming · ${stats?.passedInterviews ?? 0} passed`,
      icon: CalendarCheck,
      color: 'bg-amber-50 text-amber-600',
    },
    {
      label: 'Offers Received',
      value: stats?.offersReceived ?? 0,
      icon: Award,
      color: 'bg-emerald-50 text-emerald-600',
    },
    {
      label: 'Rejected',
      value: stats?.rejectedApplications ?? 0,
      icon: XCircle,
      color: 'bg-rose-50 text-rose-600',
    },
    {
      label: 'Success Rate',
      value: `${stats?.successRate ?? 0}%`,
      sub: 'Offers / Total applications',
      icon: TrendingUp,
      color: 'bg-violet-50 text-violet-600',
    },
  ];

  return (
    <div className="space-y-6">
      {/* Stat Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
        {metricCards.map((card) => {
          const Icon = card.icon;
          return (
            <div key={card.label} className="card p-5 flex items-start justify-between">
              <div>
                <p className="text-xs font-medium text-slate-500 uppercase tracking-wider">
                  {card.label}
                </p>
                <p className="mt-2 text-2xl font-bold text-slate-900">{card.value}</p>
                {card.sub && <p className="mt-1 text-xs text-slate-500">{card.sub}</p>}
              </div>
              <div className={`w-10 h-10 rounded-xl flex items-center justify-center ${card.color}`}>
                <Icon className="w-5 h-5" />
              </div>
            </div>
          );
        })}
      </div>

      {/* Charts Row */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="card p-5">
          <div className="flex items-center justify-between mb-4">
            <div>
              <h2 className="text-base font-semibold text-slate-900">Monthly Activity</h2>
              <p className="text-xs text-slate-500">Applications, interviews &amp; offers (last 6 months)</p>
            </div>
          </div>
          <div className="h-72">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={monthly} margin={{ top: 8, right: 8, left: -20, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="label" tick={{ fontSize: 12, fill: '#64748b' }} />
                <YAxis allowDecimals={false} tick={{ fontSize: 12, fill: '#64748b' }} />
                <Tooltip />
                <Legend wrapperStyle={{ fontSize: 12 }} />
                <Bar dataKey="applications" name="Applications" fill="#4f46e5" radius={[4, 4, 0, 0]} />
                <Bar dataKey="interviews" name="Interviews" fill="#0284c7" radius={[4, 4, 0, 0]} />
                <Bar dataKey="offers" name="Offers" fill="#059669" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </div>

        <div className="card p-5">
          <div className="mb-4">
            <h2 className="text-base font-semibold text-slate-900">Application Status Breakdown</h2>
            <p className="text-xs text-slate-500">Distribution across your placement pipeline</p>
          </div>
          {distribution.length === 0 ? (
            <div className="h-72 flex flex-col items-center justify-center text-center">
              <p className="text-sm text-slate-500 mb-3">No application data yet.</p>
              <button onClick={() => navigate('/applications/new')} className="btn-primary">
                <Plus className="w-4 h-4" /> Add your first application
              </button>
            </div>
          ) : (
            <div className="h-72 flex flex-col sm:flex-row items-center gap-4">
              <div className="w-full sm:w-3/5 h-full">
                <ResponsiveContainer width="100%" height="100%">
                  <PieChart>
                    <Pie
                      data={distribution}
                      dataKey="count"
                      nameKey="label"
                      cx="50%"
                      cy="50%"
                      innerRadius={55}
                      outerRadius={90}
                      paddingAngle={2}
                    >
                      {distribution.map((entry) => (
                        <Cell key={entry.status} fill={getStatusMeta(entry.status).color} />
                      ))}
                    </Pie>
                    <Tooltip formatter={(val, name) => [`${val} applications`, name]} />
                  </PieChart>
                </ResponsiveContainer>
              </div>
              <div className="w-full sm:w-2/5 space-y-2">
                {distribution.map((item) => (
                  <div key={item.status} className="flex items-center justify-between text-xs">
                    <div className="flex items-center gap-2">
                      <span
                        className="w-2.5 h-2.5 rounded-full"
                        style={{ backgroundColor: getStatusMeta(item.status).color }}
                      />
                      <span className="text-slate-700 font-medium">{item.label}</span>
                    </div>
                    <span className="text-slate-500 font-semibold">
                      {item.count} ({item.percentage}%)
                    </span>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      </div>

      {/* Recent Applications & Upcoming Interviews */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="card p-5">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-base font-semibold text-slate-900">Recent Applications</h2>
            <Link
              to="/applications"
              className="text-xs font-medium text-indigo-600 hover:text-indigo-700 inline-flex items-center gap-1"
            >
              View all <ArrowRight className="w-3.5 h-3.5" />
            </Link>
          </div>
          {!stats?.recentApplications?.length ? (
            <EmptyState
              icon={Briefcase}
              title="No applications yet"
              description="Track your first job or internship application to see activity here."
            />
          ) : (
            <div className="divide-y divide-slate-100">
              {stats.recentApplications.map((app) => (
                <Link
                  key={app.id}
                  to={`/applications/${app.id}`}
                  className="py-3 flex items-center justify-between gap-3 hover:bg-slate-50 -mx-2 px-2 rounded-lg transition-colors"
                >
                  <div className="min-w-0">
                    <p className="text-sm font-semibold text-slate-900 truncate">{app.jobTitle}</p>
                    <p className="text-xs text-slate-500 truncate">
                      {app.companyName} {app.appliedDate ? `· Applied ${app.appliedDate}` : ''}
                    </p>
                  </div>
                  <ApplicationStatusBadge status={app.status} />
                </Link>
              ))}
            </div>
          )}
        </div>

        <div className="card p-5">
          <div className="flex items-center justify-between mb-4">
            <h2 className="text-base font-semibold text-slate-900">Upcoming Interviews</h2>
            <Link
              to="/interviews"
              className="text-xs font-medium text-indigo-600 hover:text-indigo-700 inline-flex items-center gap-1"
            >
              Manage <ArrowRight className="w-3.5 h-3.5" />
            </Link>
          </div>
          {!stats?.upcomingInterviewList?.length ? (
            <EmptyState
              icon={CalendarCheck}
              title="No upcoming interviews"
              description="Schedule interviews from the Interviews tab or an application's detail page."
            />
          ) : (
            <div className="divide-y divide-slate-100">
              {stats.upcomingInterviewList.map((iv) => (
                <div key={iv.id} className="py-3 flex items-center justify-between gap-3">
                  <div className="min-w-0">
                    <p className="text-sm font-semibold text-slate-900 truncate">
                      {iv.companyName} — {iv.interviewRound}
                    </p>
                    <p className="text-xs text-slate-500 truncate">
                      {new Date(iv.interviewDateTime).toLocaleString()} · {iv.interviewType}
                    </p>
                  </div>
                  <InterviewResultBadge result={iv.result} />
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
