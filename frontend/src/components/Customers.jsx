import { useState, useEffect, useRef } from 'react';
import { api } from '../api';
import { Upload, Users, Search, X } from 'lucide-react';

export default function Customers() {
  const [customers, setCustomers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [uploading, setUploading] = useState(false);
  const [uploadResult, setUploadResult] = useState(null);
  const [filters, setFilters] = useState({});
  const [filterOptions, setFilterOptions] = useState({});
  const [search, setSearch] = useState('');
  const fileRef = useRef();

  useEffect(() => {
    loadCustomers();
    loadFilterOptions();
  }, []);

  async function loadCustomers(params = {}) {
    setLoading(true);
    try {
      // Filter out empty params
      const cleanParams = {};
      Object.entries(params).forEach(([k, v]) => { if (v) cleanParams[k] = v; });
      const data = await api.getCustomers(cleanParams);
      setCustomers(data);
    } catch (err) {
      console.error('Failed to load customers:', err);
    } finally {
      setLoading(false);
    }
  }

  async function loadFilterOptions() {
    try {
      const opts = await api.getFilterOptions();
      setFilterOptions(opts);
    } catch (err) {
      console.error('Failed to load filter options:', err);
    }
  }

  async function handleUpload(e) {
    const file = e.target.files[0];
    if (!file) return;
    setUploading(true);
    setUploadResult(null);
    try {
      const result = await api.uploadCustomers(file);
      setUploadResult(result);
      loadCustomers();
      loadFilterOptions();
    } catch (err) {
      setUploadResult({ success: false, message: err.message });
    } finally {
      setUploading(false);
    }
  }

  function applyFilters() {
    loadCustomers(filters);
  }

  function clearFilters() {
    setFilters({});
    loadCustomers();
  }

  const filteredCustomers = search
    ? customers.filter(c =>
        (c.name && c.name.toLowerCase().includes(search.toLowerCase())) ||
        (c.phone && c.phone.includes(search))
      )
    : customers;

  return (
    <div>
      <div className="page-header page-header-actions">
        <div>
          <h2>Customers</h2>
          <p>{customers.length.toLocaleString()} customers in database</p>
        </div>
        <div>
          <input type="file" ref={fileRef} accept=".xlsx,.csv" onChange={handleUpload} style={{ display: 'none' }} id="customer-upload" />
          <button className="btn btn-primary" onClick={() => fileRef.current.click()} disabled={uploading}>
            <Upload size={16} />
            {uploading ? 'Uploading...' : 'Upload Dataset'}
          </button>
        </div>
      </div>

      {/* Upload Result */}
      {uploadResult && (
        <div className={`card mb-4`} style={{ background: uploadResult.success ? 'var(--success-bg)' : 'var(--danger-bg)', border: `1px solid ${uploadResult.success ? 'var(--success)' : 'var(--danger)'}` }}>
          <p style={{ fontSize: '13px', color: uploadResult.success ? 'var(--success)' : 'var(--danger)' }}>
            {uploadResult.message}
          </p>
        </div>
      )}

      {customers.length === 0 && !loading ? (
        <div className="card">
          <div className="upload-area" onClick={() => fileRef.current.click()}>
            <Upload />
            <p>Upload your customer dataset to get started</p>
            <p className="upload-hint">Supports .xlsx and .csv files (personalized_clothing_dataset.xlsx)</p>
          </div>
        </div>
      ) : (
        <>
          {/* Filters */}
          <div className="filter-bar">
            <div className="form-group">
              <label>Gender</label>
              <select className="form-control" value={filters.gender || ''} onChange={e => setFilters(f => ({ ...f, gender: e.target.value }))}>
                <option value="">All</option>
                {(filterOptions.genders || []).map(g => <option key={g} value={g}>{g}</option>)}
              </select>
            </div>
            <div className="form-group">
              <label>Style</label>
              <select className="form-control" value={filters.style || ''} onChange={e => setFilters(f => ({ ...f, style: e.target.value }))}>
                <option value="">All</option>
                {(filterOptions.styles || []).map(s => <option key={s} value={s}>{s}</option>)}
              </select>
            </div>
            <div className="form-group">
              <label>Color</label>
              <select className="form-control" value={filters.color || ''} onChange={e => setFilters(f => ({ ...f, color: e.target.value }))}>
                <option value="">All</option>
                {(filterOptions.colors || []).map(c => <option key={c} value={c}>{c}</option>)}
              </select>
            </div>
            <div className="form-group">
              <label>Size</label>
              <select className="form-control" value={filters.size || ''} onChange={e => setFilters(f => ({ ...f, size: e.target.value }))}>
                <option value="">All</option>
                {(filterOptions.sizes || []).map(s => <option key={s} value={s}>{s}</option>)}
              </select>
            </div>
            <button className="btn btn-primary btn-sm" onClick={applyFilters}>Apply</button>
            <button className="btn btn-secondary btn-sm" onClick={clearFilters}>Clear</button>
          </div>

          {/* Search */}
          <div className="form-group" style={{ maxWidth: 320, marginBottom: 16 }}>
            <div style={{ position: 'relative' }}>
              <Search size={16} style={{ position: 'absolute', left: 12, top: 10, color: 'var(--text-muted)' }} />
              <input className="form-control" placeholder="Search by name or phone..." value={search} onChange={e => setSearch(e.target.value)} style={{ paddingLeft: 36 }} />
            </div>
          </div>

          {/* Table */}
          <div className="card">
            {loading ? (
              <div className="loading"><div className="spinner" /> Loading customers...</div>
            ) : (
              <div className="table-container">
                <table>
                  <thead>
                    <tr>
                      <th>ID</th>
                      <th>Name</th>
                      <th>Age</th>
                      <th>Gender</th>
                      <th>Phone</th>
                      <th>Style</th>
                      <th>Color</th>
                      <th>Size</th>
                      <th>Activity</th>
                    </tr>
                  </thead>
                  <tbody>
                    {filteredCustomers.slice(0, 100).map(c => (
                      <tr key={c.userId}>
                        <td>{c.userId}</td>
                        <td style={{ fontWeight: 500 }}>{c.name}</td>
                        <td>{c.age}</td>
                        <td>{c.gender}</td>
                        <td style={{ fontSize: 12, color: 'var(--text-secondary)' }}>{c.phone}</td>
                        <td><span className="badge badge-sent">{c.stylePreference}</span></td>
                        <td>{c.colorPreference}</td>
                        <td><span className="badge badge-draft">{c.recommendedSize}</span></td>
                        <td>{c.activityLevel}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
                {filteredCustomers.length > 100 && (
                  <p className="text-sm text-muted mt-2" style={{ padding: '12px 16px' }}>
                    Showing 100 of {filteredCustomers.length} customers
                  </p>
                )}
              </div>
            )}
          </div>
        </>
      )}
    </div>
  );
}
