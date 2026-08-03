import { useEffect, useMemo, useState } from 'react'
import './App.css'

const API_URL = 'http://localhost:8080/api/internships'

const STATUS_OPTIONS = [
  'SAVED',
  'APPLIED',
  'ASSESSMENT',
  'INTERVIEW',
  'OFFER',
  'REJECTED',
  'WITHDRAWN',
]

const EMPTY_FORM = {
  company: '',
  position: '',
  location: '',
  applicationUrl: '',
  status: 'SAVED',
  deadline: '',
  appliedDate: '',
  notes: '',
}

function App() {
  const [internships, setInternships] = useState([])
  const [formData, setFormData] = useState(EMPTY_FORM)
  const [editingId, setEditingId] = useState(null)
  const [loading, setLoading] = useState(true)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')
  const [successMessage, setSuccessMessage] = useState('')

  const [searchTerm, setSearchTerm] = useState('')
  const [statusFilter, setStatusFilter] = useState('ALL')
  const [sortOption, setSortOption] = useState('NEWEST')

  useEffect(() => {
    loadInternships()
  }, [])

  async function loadInternships() {
    setLoading(true)
    setError('')

    try {
      const response = await fetch(API_URL)

      if (!response.ok) {
        throw new Error('The internship records could not be loaded.')
      }

      const data = await response.json()
      setInternships(data)
    } catch (requestError) {
      setError(
          `${requestError.message} Make sure the Spring Boot backend is running.`,
      )
    } finally {
      setLoading(false)
    }
  }

  function handleInputChange(event) {
    const { name, value } = event.target

    setFormData((currentForm) => ({
      ...currentForm,
      [name]: value,
    }))
  }

  function handleEdit(internship) {
    setEditingId(internship.id)

    setFormData({
      company: internship.company ?? '',
      position: internship.position ?? '',
      location: internship.location ?? '',
      applicationUrl: internship.applicationUrl ?? '',
      status: internship.status ?? 'SAVED',
      deadline: internship.deadline ?? '',
      appliedDate: internship.appliedDate ?? '',
      notes: internship.notes ?? '',
    })

    setError('')
    setSuccessMessage('')
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  function handleCancelEdit() {
    setEditingId(null)
    setFormData(EMPTY_FORM)
    setError('')
    setSuccessMessage('')
  }

  function clearFilters() {
    setSearchTerm('')
    setStatusFilter('ALL')
    setSortOption('NEWEST')
  }

  async function handleSubmit(event) {
    event.preventDefault()
    setSubmitting(true)
    setError('')
    setSuccessMessage('')

    const requestBody = {
      company: formData.company.trim(),
      position: formData.position.trim(),
      location: formData.location.trim() || null,
      applicationUrl: formData.applicationUrl.trim() || null,
      status: formData.status,
      deadline: formData.deadline || null,
      appliedDate: formData.appliedDate || null,
      notes: formData.notes.trim() || null,
    }

    try {
      const response = await fetch(
          editingId === null ? API_URL : `${API_URL}/${editingId}`,
          {
            method: editingId === null ? 'POST' : 'PUT',
            headers: {
              'Content-Type': 'application/json',
            },
            body: JSON.stringify(requestBody),
          },
      )

      if (!response.ok) {
        let message =
            editingId === null
                ? 'The internship could not be saved.'
                : 'The internship could not be updated.'

        try {
          const errorData = await response.json()
          message = errorData.message || message
        } catch {
          // The backend did not return a JSON error response.
        }

        throw new Error(message)
      }

      const savedInternship = await response.json()

      if (editingId === null) {
        setInternships((currentInternships) => [
          savedInternship,
          ...currentInternships,
        ])
        setSuccessMessage('Internship added successfully.')
      } else {
        setInternships((currentInternships) =>
            currentInternships.map((internship) =>
                internship.id === editingId ? savedInternship : internship,
            ),
        )
        setSuccessMessage('Internship updated successfully.')
      }

      setEditingId(null)
      setFormData(EMPTY_FORM)
    } catch (requestError) {
      setError(requestError.message)
    } finally {
      setSubmitting(false)
    }
  }

  async function handleDelete(id) {
    const confirmed = window.confirm(
        'Are you sure you want to delete this internship?',
    )

    if (!confirmed) {
      return
    }

    setError('')
    setSuccessMessage('')

    try {
      const response = await fetch(`${API_URL}/${id}`, {
        method: 'DELETE',
      })

      if (!response.ok) {
        throw new Error('The internship could not be deleted.')
      }

      if (editingId === id) {
        setEditingId(null)
        setFormData(EMPTY_FORM)
      }

      setInternships((currentInternships) =>
          currentInternships.filter((internship) => internship.id !== id),
      )
      setSuccessMessage('Internship deleted successfully.')
    } catch (requestError) {
      setError(requestError.message)
    }
  }

  const statistics = useMemo(
      () => ({
        total: internships.length,
        applied: internships.filter(
            (internship) => internship.status === 'APPLIED',
        ).length,
        interviews: internships.filter(
            (internship) => internship.status === 'INTERVIEW',
        ).length,
        offers: internships.filter(
            (internship) => internship.status === 'OFFER',
        ).length,
      }),
      [internships],
  )

  const visibleInternships = useMemo(() => {
    const normalizedSearch = searchTerm.trim().toLowerCase()

    const filteredInternships = internships.filter((internship) => {
      const matchesSearch =
          normalizedSearch === '' ||
          internship.company?.toLowerCase().includes(normalizedSearch) ||
          internship.position?.toLowerCase().includes(normalizedSearch) ||
          internship.location?.toLowerCase().includes(normalizedSearch)

      const matchesStatus =
          statusFilter === 'ALL' || internship.status === statusFilter

      return matchesSearch && matchesStatus
    })

    return [...filteredInternships].sort((first, second) => {
      switch (sortOption) {
        case 'OLDEST':
          return Number(first.id) - Number(second.id)

        case 'COMPANY':
          return first.company.localeCompare(second.company)

        case 'DEADLINE': {
          if (!first.deadline && !second.deadline) {
            return 0
          }

          if (!first.deadline) {
            return 1
          }

          if (!second.deadline) {
            return -1
          }

          return first.deadline.localeCompare(second.deadline)
        }

        case 'NEWEST':
        default:
          return Number(second.id) - Number(first.id)
      }
    })
  }, [internships, searchTerm, statusFilter, sortOption])

  const filtersAreActive =
      searchTerm.trim() !== '' ||
      statusFilter !== 'ALL' ||
      sortOption !== 'NEWEST'

  return (
      <main className="app-shell">
        <header className="page-header">
          <div>
            <p className="eyebrow">Career Application Dashboard</p>
            <h1>Internship Tracker</h1>
            <p className="subtitle">
              Organize opportunities and monitor your application progress.
            </p>
          </div>

          <button
              className="refresh-button"
              type="button"
              onClick={loadInternships}
              disabled={loading}
          >
            {loading ? 'Refreshing…' : 'Refresh internships'}
          </button>
        </header>

        <section className="statistics" aria-label="Application statistics">
          <article className="stat-card">
            <span>Total</span>
            <strong>{statistics.total}</strong>
          </article>

          <article className="stat-card">
            <span>Applied</span>
            <strong>{statistics.applied}</strong>
          </article>

          <article className="stat-card">
            <span>Interviews</span>
            <strong>{statistics.interviews}</strong>
          </article>

          <article className="stat-card">
            <span>Offers</span>
            <strong>{statistics.offers}</strong>
          </article>
        </section>

        {error && <div className="message error-message">{error}</div>}

        {successMessage && (
            <div className="message success-message">{successMessage}</div>
        )}

        <section className="dashboard-grid">
          <section className="panel">
            <div className="panel-heading">
              <p className="eyebrow">
                {editingId === null
                    ? 'New opportunity'
                    : 'Editing opportunity'}
              </p>

              <h2>
                {editingId === null ? 'Add an internship' : 'Edit internship'}
              </h2>
            </div>

            <form className="internship-form" onSubmit={handleSubmit}>
              <label>
                Company *
                <input
                    name="company"
                    type="text"
                    value={formData.company}
                    onChange={handleInputChange}
                    maxLength={150}
                    required
                    placeholder="Example: NASA"
                />
              </label>

              <label>
                Position *
                <input
                    name="position"
                    type="text"
                    value={formData.position}
                    onChange={handleInputChange}
                    maxLength={200}
                    required
                    placeholder="Example: Software Engineering Intern"
                />
              </label>

              <label>
                Location
                <input
                    name="location"
                    type="text"
                    value={formData.location}
                    onChange={handleInputChange}
                    maxLength={150}
                    placeholder="Example: Greenbelt, MD"
                />
              </label>

              <label>
                Application URL
                <input
                    name="applicationUrl"
                    type="url"
                    value={formData.applicationUrl}
                    onChange={handleInputChange}
                    maxLength={500}
                    placeholder="https://example.com/job"
                />
              </label>

              <label>
                Status
                <select
                    name="status"
                    value={formData.status}
                    onChange={handleInputChange}
                >
                  {STATUS_OPTIONS.map((status) => (
                      <option key={status} value={status}>
                        {status.replace('_', ' ')}
                      </option>
                  ))}
                </select>
              </label>

              <div className="date-row">
                <label>
                  Deadline
                  <input
                      name="deadline"
                      type="date"
                      value={formData.deadline}
                      onChange={handleInputChange}
                  />
                </label>

                <label>
                  Applied date
                  <input
                      name="appliedDate"
                      type="date"
                      value={formData.appliedDate}
                      onChange={handleInputChange}
                  />
                </label>
              </div>

              <label>
                Notes
                <textarea
                    name="notes"
                    value={formData.notes}
                    onChange={handleInputChange}
                    rows={4}
                    placeholder="Requirements, contacts, interview preparation…"
                />
              </label>

              <button
                  className="primary-button"
                  type="submit"
                  disabled={submitting}
              >
                {submitting
                    ? 'Saving…'
                    : editingId === null
                        ? 'Add internship'
                        : 'Save changes'}
              </button>

              {editingId !== null && (
                  <button
                      className="refresh-button"
                      type="button"
                      onClick={handleCancelEdit}
                      disabled={submitting}
                  >
                    Cancel edit
                  </button>
              )}
            </form>
          </section>

          <section className="panel">
            <div className="panel-heading">
              <p className="eyebrow">Application pipeline</p>
              <h2>Your internships</h2>
            </div>

            <section className="filter-controls" aria-label="Internship filters">
              <label>
                Search
                <input
                    type="search"
                    value={searchTerm}
                    onChange={(event) => setSearchTerm(event.target.value)}
                    placeholder="Company, position, or location"
                />
              </label>

              <label>
                Status
                <select
                    value={statusFilter}
                    onChange={(event) => setStatusFilter(event.target.value)}
                >
                  <option value="ALL">All statuses</option>

                  {STATUS_OPTIONS.map((status) => (
                      <option key={status} value={status}>
                        {status.replace('_', ' ')}
                      </option>
                  ))}
                </select>
              </label>

              <label>
                Sort by
                <select
                    value={sortOption}
                    onChange={(event) => setSortOption(event.target.value)}
                >
                  <option value="NEWEST">Newest added</option>
                  <option value="OLDEST">Oldest added</option>
                  <option value="COMPANY">Company A–Z</option>
                  <option value="DEADLINE">Nearest deadline</option>
                </select>
              </label>

              <div className="filter-summary">
                <p>
                  Showing <strong>{visibleInternships.length}</strong> of{' '}
                  <strong>{internships.length}</strong> internships
                </p>

                <button
                    className="refresh-button"
                    type="button"
                    onClick={clearFilters}
                    disabled={!filtersAreActive}
                >
                  Clear filters
                </button>
              </div>
            </section>

            {loading && <p className="empty-state">Loading internships…</p>}

            {!loading && internships.length === 0 && (
                <p className="empty-state">
                  No internships yet. Add your first opportunity using the form.
                </p>
            )}

            {!loading &&
                internships.length > 0 &&
                visibleInternships.length === 0 && (
                    <p className="empty-state">
                      No internships match your current search and filters.
                    </p>
                )}

            <div className="internship-list">
              {visibleInternships.map((internship) => (
                  <article className="internship-card" key={internship.id}>
                    <div className="card-heading">
                      <div>
                        <h3>{internship.company}</h3>
                        <p>{internship.position}</p>
                      </div>

                      <span
                          className={`status status-${internship.status.toLowerCase()}`}
                      >
                    {internship.status}
                  </span>
                    </div>

                    <dl className="internship-details">
                      <div>
                        <dt>Location</dt>
                        <dd>{internship.location || 'Not specified'}</dd>
                      </div>

                      <div>
                        <dt>Deadline</dt>
                        <dd>{internship.deadline || 'Not specified'}</dd>
                      </div>

                      <div>
                        <dt>Applied</dt>
                        <dd>{internship.appliedDate || 'Not applied yet'}</dd>
                      </div>
                    </dl>

                    {internship.notes && (
                        <p className="internship-notes">{internship.notes}</p>
                    )}

                    <div className="card-actions">
                      {internship.applicationUrl && (
                          <a
                              href={internship.applicationUrl}
                              target="_blank"
                              rel="noreferrer"
                          >
                            Open application
                          </a>
                      )}

                      <button
                          className="refresh-button"
                          type="button"
                          onClick={() => handleEdit(internship)}
                          disabled={submitting}
                      >
                        Edit
                      </button>

                      <button
                          className="delete-button"
                          type="button"
                          onClick={() => handleDelete(internship.id)}
                          disabled={submitting}
                      >
                        Delete
                      </button>
                    </div>
                  </article>
              ))}
            </div>
          </section>
        </section>
      </main>
  )
}

export default App