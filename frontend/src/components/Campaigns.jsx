import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api';
import { Plus, Megaphone, Send, Eye } from 'lucide-react';

export default function Campaigns() {
  const [campaigns, setCampaigns] = useState([]);
  const [segments, setSegments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showCreate, setShowCreate] = useState(false);
  const [form, setForm] = useState({ name: '', segmentId: '', messageTemplate: '' });
  const navigate = useNavigate();

  useEffect(() => {
    loadCampaigns();
    loadSegments();
  }, []);

  async function loadCampaigns() {
    try {
      setCampaigns(await api.getCampaigns());
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  }

  async function loadSegments() {
    try {
      setSegments(await api.getSegments());
    } catch (err) {
      console.error(err);
    }
  }

  async function handleCreate(e) {
    e.preventDefault();
    try {
      const campaign = await api.createCampaign({
        name: form.name,
        segmentId: parseInt(form.segmentId),
        messageTemplate: form.messageTemplate || 'Hi [Customer Name], check out our latest collection!',
      });
      setShowCreate(false);
      setForm({ name: '', segmentId: '', messageTemplate: '' });
      navigate(`/campaigns/${campaign.id}`);
    } catch (err) {
      alert('Failed to create campaign: ' + err.message);
    }
  }

  if (loading) return <div className="loading"><div className="spinner" /> Loading campaigns...</div>;

  return (
    <div>
      <div className="page-header page-header-actions">
        <div>
          <h2>Campaigns</h2>
          <p>Create and manage marketing campaigns for your customer segments</p>
        </div>
        <button className="btn btn-primary" onClick={() => setShowCreate(true)}>
          <Plus size={16} /> New Campaign
        </button>
      </div>

      {campaigns.length === 0 ? (
        <div className="card">
          <div className="empty-state">
            <Megaphone size={48} />
            <h3>No campaigns yet</h3>
            <p>Create your first campaign to start engaging with your customers.</p>
          </div>
        </div>
      ) : (
        <div className="card">
          <div className="table-container">
            <table>
              <thead>
                <tr>
                  <th>Campaign</th>
                  <th>Status</th>
                  <th>Recipients</th>
                  <th>Created</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {campaigns.map(c => (
                  <tr key={c.id} style={{ cursor: 'pointer' }} onClick={() => navigate(`/campaigns/${c.id}`)}>
                    <td style={{ fontWeight: 500 }}>{c.name}</td>
                    <td><span className={`badge badge-${c.status?.toLowerCase()}`}>{c.status}</span></td>
                    <td>{c.totalRecipients}</td>
                    <td style={{ fontSize: 12, color: 'var(--text-secondary)' }}>{new Date(c.createdAt).toLocaleDateString()}</td>
                    <td>
                      <button className="btn btn-secondary btn-sm" onClick={e => { e.stopPropagation(); navigate(`/campaigns/${c.id}`); }}>
                        <Eye size={14} /> View
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Create Modal */}
      {showCreate && (
        <div className="modal-overlay" onClick={() => setShowCreate(false)}>
          <div className="modal" onClick={e => e.stopPropagation()}>
            <h3>Create Campaign</h3>
            <form onSubmit={handleCreate}>
              <div className="form-group">
                <label>Campaign Name *</label>
                <input className="form-control" required value={form.name} onChange={e => setForm(f => ({ ...f, name: e.target.value }))} placeholder="e.g. Summer Blue Collection" />
              </div>
              <div className="form-group">
                <label>Target Segment *</label>
                <select className="form-control" required value={form.segmentId} onChange={e => setForm(f => ({ ...f, segmentId: e.target.value }))}>
                  <option value="">Select a segment</option>
                  {segments.map(s => (
                    <option key={s.id} value={s.id}>{s.name} ({s.customerCount} customers)</option>
                  ))}
                </select>
              </div>
              <div className="form-group">
                <label>Message Template</label>
                <textarea className="form-control" value={form.messageTemplate} onChange={e => setForm(f => ({ ...f, messageTemplate: e.target.value }))} placeholder="Hi [Customer Name], check out our latest collection!" rows={3} />
                <p style={{ fontSize: 11, color: 'var(--text-muted)', marginTop: 4 }}>Use [Customer Name] as placeholder. You can also use AI to draft a message after creation.</p>
              </div>
              <div className="modal-actions">
                <button type="button" className="btn btn-secondary" onClick={() => setShowCreate(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary">Create Campaign</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
