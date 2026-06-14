import { useState, useEffect } from 'react';
import { api } from '../api';
import { Users, Package, Layers, Megaphone, Send, CheckCircle, XCircle, Eye, MousePointerClick } from 'lucide-react';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, PieChart, Pie, Cell, Legend } from 'recharts';

const STATUS_COLORS = {
  PENDING: '#f59e0b',
  SENT: '#3b82f6',
  DELIVERED: '#10b981',
  FAILED: '#ef4444',
  OPENED: '#8b5cf6',
  READ: '#2563eb',
  CLICKED: '#059669',
};

export default function Dashboard() {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadDashboard();
  }, []);

  async function loadDashboard() {
    try {
      const result = await api.getDashboard();
      setData(result);
    } catch (err) {
      console.error('Failed to load dashboard:', err);
    } finally {
      setLoading(false);
    }
  }

  if (loading) return <div className="loading"><div className="spinner" /> Loading dashboard...</div>;
  if (!data) return <div className="empty-state"><h3>Unable to load dashboard</h3><p>Make sure the backend is running.</p></div>;

  const commStats = data.communicationStats || {};
  const chartData = Object.entries(commStats)
    .filter(([key]) => key !== 'PENDING')
    .map(([name, value]) => ({ name, value }));

  const pieData = chartData.filter(d => d.value > 0);

  return (
    <div>
      <div className="page-header">
        <h2>Dashboard</h2>
        <p>Overview of your CRM performance and campaign analytics</p>
      </div>

      {/* Stats Grid */}
      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-icon indigo"><Users size={18} /></div>
          <div className="stat-label">Total Customers</div>
          <div className="stat-value">{(data.totalCustomers || 0).toLocaleString()}</div>
        </div>
        <div className="stat-card">
          <div className="stat-icon blue"><Package size={18} /></div>
          <div className="stat-label">Products</div>
          <div className="stat-value">{(data.totalProducts || 0).toLocaleString()}</div>
        </div>
        <div className="stat-card">
          <div className="stat-icon green"><Layers size={18} /></div>
          <div className="stat-label">Segments</div>
          <div className="stat-value">{data.totalSegments || 0}</div>
        </div>
        <div className="stat-card">
          <div className="stat-icon amber"><Megaphone size={18} /></div>
          <div className="stat-label">Campaigns</div>
          <div className="stat-value">{data.totalCampaigns || 0}</div>
        </div>
      </div>

      {/* Charts */}
      {data.totalCommunications > 0 && (
        <div className="charts-grid">
          <div className="card">
            <div className="card-header"><h3>Communication Status</h3></div>
            <ResponsiveContainer width="100%" height={280}>
              <BarChart data={chartData}>
                <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                <XAxis dataKey="name" tick={{ fontSize: 11 }} />
                <YAxis tick={{ fontSize: 11 }} />
                <Tooltip />
                <Bar dataKey="value" radius={[4, 4, 0, 0]}>
                  {chartData.map((entry) => (
                    <Cell key={entry.name} fill={STATUS_COLORS[entry.name] || '#94a3b8'} />
                  ))}
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          </div>

          <div className="card">
            <div className="card-header"><h3>Delivery Breakdown</h3></div>
            <ResponsiveContainer width="100%" height={280}>
              <PieChart>
                <Pie data={pieData} cx="50%" cy="50%" outerRadius={90} dataKey="value" label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}>
                  {pieData.map((entry) => (
                    <Cell key={entry.name} fill={STATUS_COLORS[entry.name] || '#94a3b8'} />
                  ))}
                </Pie>
                <Tooltip />
              </PieChart>
            </ResponsiveContainer>
          </div>
        </div>
      )}

      {/* Recent Campaigns */}
      {data.recentCampaigns && data.recentCampaigns.length > 0 && (
        <div className="card">
          <div className="card-header"><h3>Recent Campaigns</h3></div>
          <div className="table-container">
            <table>
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Status</th>
                  <th>Recipients</th>
                  <th>Created</th>
                </tr>
              </thead>
              <tbody>
                {data.recentCampaigns.map(c => (
                  <tr key={c.id}>
                    <td style={{ fontWeight: 500 }}>{c.name}</td>
                    <td><span className={`badge badge-${c.status?.toLowerCase()}`}>{c.status}</span></td>
                    <td>{c.totalRecipients}</td>
                    <td>{new Date(c.createdAt).toLocaleDateString()}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {data.totalCommunications === 0 && data.totalCampaigns === 0 && (
        <div className="card">
          <div className="empty-state">
            <Megaphone size={48} />
            <h3>No campaigns yet</h3>
            <p>Upload customer data, create segments, and launch your first campaign to see analytics here.</p>
          </div>
        </div>
      )}
    </div>
  );
}
