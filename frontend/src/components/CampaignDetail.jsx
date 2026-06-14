import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { api } from '../api';
import { ArrowLeft, Sparkles, Send, Package, RefreshCw } from 'lucide-react';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Cell } from 'recharts';

const STATUS_COLORS = {
  PENDING: '#f59e0b',
  SENT: '#3b82f6',
  DELIVERED: '#10b981',
  FAILED: '#ef4444',
  OPENED: '#8b5cf6',
  READ: '#2563eb',
  CLICKED: '#059669',
};

export default function CampaignDetail() {
  const { id } = useParams();
  const navigate = useNavigate();
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [aiMessageLoading, setAiMessageLoading] = useState(false);
  const [aiRecommendLoading, setAiRecommendLoading] = useState(false);
  const [aiMessage, setAiMessage] = useState('');
  const [aiRecommendation, setAiRecommendation] = useState('');
  const [messageEdit, setMessageEdit] = useState('');
  const [sending, setSending] = useState(false);

  useEffect(() => {
    loadCampaign();
  }, [id]);

  async function loadCampaign() {
    try {
      const result = await api.getCampaign(id);
      setData(result);
      setMessageEdit(result.campaign?.messageTemplate || '');
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  }

  async function handleAiDraft() {
    setAiMessageLoading(true);
    try {
      const result = await api.aiDraftMessage(id);
      setAiMessage(result.message);
      setMessageEdit(result.message);
    } catch (err) {
      setAiMessage('Failed to generate message. Ensure AI service is running.');
    } finally {
      setAiMessageLoading(false);
    }
  }

  async function handleAiRecommend() {
    setAiRecommendLoading(true);
    try {
      const result = await api.aiRecommendProducts(id);
      setAiRecommendation(result.recommendation);
    } catch (err) {
      setAiRecommendation('Failed to get recommendations.');
    } finally {
      setAiRecommendLoading(false);
    }
  }

  async function handleSaveMessage() {
    try {
      await api.updateMessage(id, messageEdit);
      loadCampaign();
    } catch (err) {
      alert('Failed to save message');
    }
  }

  async function handleSend() {
    if (!confirm(`Send this campaign to ${data.campaign.totalRecipients} recipients?`)) return;
    setSending(true);
    try {
      await api.sendCampaign(id);
      // Wait a moment then reload to see status updates
      setTimeout(() => {
        loadCampaign();
        setSending(false);
      }, 2000);
    } catch (err) {
      alert('Failed to send: ' + err.message);
      setSending(false);
    }
  }

  if (loading) return <div className="loading"><div className="spinner" /> Loading campaign...</div>;
  if (!data) return <div className="empty-state"><h3>Campaign not found</h3></div>;

  const { campaign, stats, communications, segment } = data;
  const chartData = stats ? Object.entries(stats).filter(([k]) => k !== 'PENDING').map(([name, value]) => ({ name, value })) : [];
  const isDraft = campaign.status === 'DRAFT';

  return (
    <div>
      <div className="page-header">
        <button className="btn btn-secondary btn-sm mb-4" onClick={() => navigate('/campaigns')}>
          <ArrowLeft size={14} /> Back to Campaigns
        </button>
        <div className="page-header-actions">
          <div>
            <h2>{campaign.name}</h2>
            <p>
              <span className={`badge badge-${campaign.status?.toLowerCase()}`}>{campaign.status}</span>
              {segment && <span className="text-sm text-muted" style={{ marginLeft: 12 }}>Segment: {segment.name} ({campaign.totalRecipients} recipients)</span>}
            </p>
          </div>
          <div className="flex gap-2">
            <button className="btn btn-secondary" onClick={loadCampaign}>
              <RefreshCw size={14} /> Refresh
            </button>
            {isDraft && (
              <button className="btn btn-success" onClick={handleSend} disabled={sending}>
                <Send size={14} /> {sending ? 'Sending...' : 'Send Campaign'}
              </button>
            )}
          </div>
        </div>
      </div>

      {/* Campaign Message */}
      <div className="card mb-4">
        <div className="card-header">
          <h3>Campaign Message</h3>
          {isDraft && (
            <div className="flex gap-2">
              <button className="btn btn-secondary btn-sm" onClick={handleAiDraft} disabled={aiMessageLoading}>
                <Sparkles size={14} /> {aiMessageLoading ? 'Drafting...' : 'AI Draft'}
              </button>
            </div>
          )}
        </div>
        {isDraft ? (
          <>
            <textarea className="form-control" value={messageEdit} onChange={e => setMessageEdit(e.target.value)} rows={4} />
            <div className="flex gap-2 mt-2" style={{ justifyContent: 'flex-end' }}>
              <button className="btn btn-primary btn-sm" onClick={handleSaveMessage}>Save Message</button>
            </div>
          </>
        ) : (
          <p style={{ fontSize: 14, lineHeight: 1.7 }}>{campaign.messageTemplate}</p>
        )}

        {aiMessage && (
          <div className="ai-box mt-4">
            <div className="ai-header"><Sparkles size={14} /> AI-Generated Message</div>
            <div className="ai-content">{aiMessage}</div>
          </div>
        )}
      </div>

      {/* AI Product Recommendations */}
      {isDraft && (
        <div className="card mb-4">
          <div className="card-header">
            <h3>Product Recommendations</h3>
            <button className="btn btn-secondary btn-sm" onClick={handleAiRecommend} disabled={aiRecommendLoading}>
              <Package size={14} /> {aiRecommendLoading ? 'Loading...' : 'AI Recommend'}
            </button>
          </div>
          {aiRecommendation ? (
            <div className="ai-box">
              <div className="ai-header"><Sparkles size={14} /> AI Product Recommendations</div>
              <div className="ai-content">{aiRecommendation}</div>
            </div>
          ) : (
            <p className="text-sm text-muted">Click "AI Recommend" to get product recommendations matched to this segment.</p>
          )}
        </div>
      )}

      {/* Campaign Stats */}
      {stats && Object.values(stats).some(v => v > 0) && (
        <>
          <div className="stats-grid">
            {Object.entries(stats).map(([status, count]) => (
              <div className="stat-card" key={status}>
                <div className="stat-label">{status}</div>
                <div className="stat-value">{count}</div>
              </div>
            ))}
          </div>

          <div className="card mb-4">
            <div className="card-header"><h3>Delivery Status</h3></div>
            <ResponsiveContainer width="100%" height={250}>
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
        </>
      )}

      {/* Communications Log */}
      {communications && communications.length > 0 && (
        <div className="card">
          <div className="card-header"><h3>Communication Log ({communications.length})</h3></div>
          <div className="table-container">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Customer</th>
                  <th>Channel</th>
                  <th>Status</th>
                  <th>Sent At</th>
                  <th>Updated</th>
                </tr>
              </thead>
              <tbody>
                {communications.slice(0, 50).map(c => (
                  <tr key={c.id}>
                    <td>{c.id}</td>
                    <td style={{ fontWeight: 500 }}>{c.customerName}</td>
                    <td><span className="badge badge-draft">{c.channel}</span></td>
                    <td><span className={`badge badge-${c.status?.toLowerCase()}`}>{c.status}</span></td>
                    <td style={{ fontSize: 12, color: 'var(--text-secondary)' }}>{c.sentAt ? new Date(c.sentAt).toLocaleString() : '-'}</td>
                    <td style={{ fontSize: 12, color: 'var(--text-secondary)' }}>{c.updatedAt ? new Date(c.updatedAt).toLocaleString() : '-'}</td>
                  </tr>
                ))}
              </tbody>
            </table>
            {communications.length > 50 && (
              <p className="text-sm text-muted" style={{ padding: 12 }}>Showing 50 of {communications.length} communications</p>
            )}
          </div>
        </div>
      )}
    </div>
  );
}
