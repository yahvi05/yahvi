import { useState, useEffect } from 'react';
import { api } from '../api';
import { Plus, Sparkles, Trash2, Users, Layers } from 'lucide-react';

export default function Segments() {
  const [segments, setSegments] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showCreate, setShowCreate] = useState(false);
  const [filterOptions, setFilterOptions] = useState({});
  const [aiSuggestion, setAiSuggestion] = useState('');
  const [aiLoading, setAiLoading] = useState(false);
  const [form, setForm] = useState({
    name: '',
    description: '',
    gender: '',
    stylePreference: '',
    colorPreference: '',
    recommendedSize: '',
    activityLevel: '',
    minAge: '',
    maxAge: '',
  });

  useEffect(() => {
    loadSegments();
    loadFilterOptions();
  }, []);

  async function loadSegments() {
    try {
      const data = await api.getSegments();
      setSegments(data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  }

  async function loadFilterOptions() {
    try {
      setFilterOptions(await api.getFilterOptions());
    } catch (err) {
      console.error(err);
    }
  }

  async function handleCreate(e) {
    e.preventDefault();
    const criteria = {};
    if (form.gender) criteria.gender = form.gender;
    if (form.stylePreference) criteria.stylePreference = form.stylePreference;
    if (form.colorPreference) criteria.colorPreference = form.colorPreference;
    if (form.recommendedSize) criteria.recommendedSize = form.recommendedSize;
    if (form.activityLevel) criteria.activityLevel = form.activityLevel;
    if (form.minAge) criteria.minAge = parseInt(form.minAge);
    if (form.maxAge) criteria.maxAge = parseInt(form.maxAge);

    try {
      await api.createSegment({
        name: form.name,
        description: form.description,
        criteria,
      });
      setShowCreate(false);
      setForm({ name: '', description: '', gender: '', stylePreference: '', colorPreference: '', recommendedSize: '', activityLevel: '', minAge: '', maxAge: '' });
      loadSegments();
    } catch (err) {
      alert('Failed to create segment: ' + err.message);
    }
  }

  async function handleDelete(id) {
    if (!confirm('Delete this segment?')) return;
    try {
      await api.deleteSegment(id);
      loadSegments();
    } catch (err) {
      alert('Failed to delete: ' + err.message);
    }
  }

  async function handleAiSuggest() {
    setAiLoading(true);
    setAiSuggestion('');
    try {
      const result = await api.aiSuggestSegments();
      setAiSuggestion(result.suggestion);
    } catch (err) {
      setAiSuggestion('Failed to get AI suggestions. Make sure the AI service is running.');
    } finally {
      setAiLoading(false);
    }
  }

  function parseCriteria(criteriaStr) {
    try {
      const c = JSON.parse(criteriaStr);
      return Object.entries(c).map(([k, v]) => `${k}: ${v}`).join(', ');
    } catch {
      return criteriaStr;
    }
  }

  if (loading) return <div className="loading"><div className="spinner" /> Loading segments...</div>;

  return (
    <div>
      <div className="page-header page-header-actions">
        <div>
          <h2>Segments</h2>
          <p>Create customer segments for targeted campaigns</p>
        </div>
        <div className="flex gap-2">
          <button className="btn btn-secondary" onClick={handleAiSuggest} disabled={aiLoading}>
            <Sparkles size={16} />
            {aiLoading ? 'Thinking...' : 'AI Suggest'}
          </button>
          <button className="btn btn-primary" onClick={() => setShowCreate(true)}>
            <Plus size={16} /> New Segment
          </button>
        </div>
      </div>

      {/* AI Suggestions */}
      {aiSuggestion && (
        <div className="ai-box mb-4">
          <div className="ai-header">
            <Sparkles size={16} /> AI-Suggested Segments
          </div>
          <div className="ai-content">{aiSuggestion}</div>
        </div>
      )}

      {/* Segment List */}
      {segments.length === 0 ? (
        <div className="card">
          <div className="empty-state">
            <Layers size={48} />
            <h3>No segments yet</h3>
            <p>Create your first customer segment or let AI suggest segments for you.</p>
          </div>
        </div>
      ) : (
        <div className="card">
          <div className="table-container">
            <table>
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Description</th>
                  <th>Criteria</th>
                  <th>Customers</th>
                  <th>Created</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {segments.map(s => (
                  <tr key={s.id}>
                    <td style={{ fontWeight: 500 }}>{s.name}</td>
                    <td style={{ maxWidth: 200, fontSize: 12, color: 'var(--text-secondary)' }}>{s.description}</td>
                    <td style={{ fontSize: 11, color: 'var(--text-muted)', maxWidth: 250 }}>{parseCriteria(s.criteria)}</td>
                    <td>
                      <span className="flex items-center gap-2">
                        <Users size={14} style={{ color: 'var(--accent)' }} />
                        {s.customerCount}
                      </span>
                    </td>
                    <td style={{ fontSize: 12, color: 'var(--text-secondary)' }}>{new Date(s.createdAt).toLocaleDateString()}</td>
                    <td>
                      <button className="btn btn-secondary btn-sm" onClick={() => handleDelete(s.id)}>
                        <Trash2 size={14} />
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
            <h3>Create Segment</h3>
            <form onSubmit={handleCreate}>
              <div className="form-group">
                <label>Segment Name *</label>
                <input className="form-control" required value={form.name} onChange={e => setForm(f => ({ ...f, name: e.target.value }))} placeholder="e.g. Casual Blue Men" />
              </div>
              <div className="form-group">
                <label>Description</label>
                <input className="form-control" value={form.description} onChange={e => setForm(f => ({ ...f, description: e.target.value }))} placeholder="Brief description of this segment" />
              </div>

              <p style={{ fontSize: 12, fontWeight: 600, color: 'var(--text-secondary)', marginBottom: 12, marginTop: 20, textTransform: 'uppercase', letterSpacing: '0.06em' }}>Filter Criteria</p>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
                <div className="form-group">
                  <label>Gender</label>
                  <select className="form-control" value={form.gender} onChange={e => setForm(f => ({ ...f, gender: e.target.value }))}>
                    <option value="">Any</option>
                    {(filterOptions.genders || []).map(g => <option key={g} value={g}>{g}</option>)}
                  </select>
                </div>
                <div className="form-group">
                  <label>Style Preference</label>
                  <select className="form-control" value={form.stylePreference} onChange={e => setForm(f => ({ ...f, stylePreference: e.target.value }))}>
                    <option value="">Any</option>
                    {(filterOptions.styles || []).map(s => <option key={s} value={s}>{s}</option>)}
                  </select>
                </div>
                <div className="form-group">
                  <label>Color Preference</label>
                  <select className="form-control" value={form.colorPreference} onChange={e => setForm(f => ({ ...f, colorPreference: e.target.value }))}>
                    <option value="">Any</option>
                    {(filterOptions.colors || []).map(c => <option key={c} value={c}>{c}</option>)}
                  </select>
                </div>
                <div className="form-group">
                  <label>Size</label>
                  <select className="form-control" value={form.recommendedSize} onChange={e => setForm(f => ({ ...f, recommendedSize: e.target.value }))}>
                    <option value="">Any</option>
                    {(filterOptions.sizes || []).map(s => <option key={s} value={s}>{s}</option>)}
                  </select>
                </div>
                <div className="form-group">
                  <label>Activity Level</label>
                  <select className="form-control" value={form.activityLevel} onChange={e => setForm(f => ({ ...f, activityLevel: e.target.value }))}>
                    <option value="">Any</option>
                    {(filterOptions.activityLevels || []).map(a => <option key={a} value={a}>{a}</option>)}
                  </select>
                </div>
                <div className="form-group">
                  <label>Min Age</label>
                  <input className="form-control" type="number" value={form.minAge} onChange={e => setForm(f => ({ ...f, minAge: e.target.value }))} placeholder="e.g. 18" />
                </div>
                <div className="form-group">
                  <label>Max Age</label>
                  <input className="form-control" type="number" value={form.maxAge} onChange={e => setForm(f => ({ ...f, maxAge: e.target.value }))} placeholder="e.g. 35" />
                </div>
              </div>

              <div className="modal-actions">
                <button type="button" className="btn btn-secondary" onClick={() => setShowCreate(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary">Create Segment</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
