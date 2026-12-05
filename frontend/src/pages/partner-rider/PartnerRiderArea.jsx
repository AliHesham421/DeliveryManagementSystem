import { useEffect, useState } from 'react'
import '../Auth.css'
import './PartnerRider.css'

const base = '/api/member3'
async function request(path, body) {
  const response = await fetch(base + path, {
    credentials: 'include',
    ...(body === undefined
      ? {}
      : {
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(body),
        }),
  })
  const data = await response.json().catch(() => ({}))
  if (!response.ok)
    throw Object.assign(
      new Error(data.message || 'Request failed. Check your connection and try again.'),
      { status: response.status },
    )
  return data
}
const label = (s) => s.replaceAll('_', ' ').replace(/^./, (c) => c.toUpperCase())
const display = (v, k) =>
  v == null
    ? '—'
    : typeof v === 'boolean'
      ? v
        ? 'Yes'
        : 'No'
      : /price|revenue|earnings|(?:^|_)fees?(?:_|$)|discount_amount/.test(k)
        ? `${Number(v).toFixed(2)} EGP`
        : String(v)
const field = (name, maxLength, type = 'text', required = true, extra = {}) => ({
  name,
  maxLength,
  type,
  required,
  ...extra,
})
const phone = field('phone', 11, 'tel', false, { pattern: '[0-9]{11}', title: '11 digits' })
const zone = { name: 'zone_id', required: true, options: [] }
const account = [
  field('first_name', 30),
  field('middle_name', 30, 'text', false),
  field('last_name', 30),
  field('username', 30),
  field('password', 30, 'password'),
  field('email', 100, 'email'),
  phone,
  field('dob', 10, 'date', false, { max: new Date().toISOString().slice(0, 10) }),
]
const hours = [field('opening_hour', 8, 'time'), field('closing_hour', 8, 'time')]
const businessFields = [
  field('name', 100),
  field('description', 255, 'text', false),
  field('link_website', 255, 'url', false),
  zone,
  ...hours,
  field('expected_delivery_time', null, 'number', true, { min: 1, step: 1 }),
  phone,
  {
    name: 'business_type',
    options: [
      ['Restaurant', 'Restaurant'],
      ['Pharmacy', 'Pharmacy'],
    ],
    required: true,
  },
]
const productFields = [
  field('name', 100),
  field('description', 255, 'text', false),
  field('category', 50),
  field('price', null, 'number', true, { min: 0.01, max: 99999999.99, step: 0.01 }),
  {
    name: 'is_available',
    options: [
      ['true', 'Available'],
      ['false', 'Inactive'],
    ],
    required: true,
  },
]
function Fields({ fields, values, setValues, zones = [] }) {
  return (
    <div className="pr-fields">
      {fields.map(({ name, options, ...props }) => (
        <label key={name}>
          {label(name)}
          {name === 'expected_delivery_time' ? ' (minutes)' : ''}
          {!props.required ? ' (optional)' : ''}
          {options ? (
            <select
              required={props.required}
              value={values[name] ?? ''}
              onChange={(e) =>
                setValues({
                  ...values,
                  [name]:
                    name === 'is_available' && e.target.value !== ''
                      ? e.target.value === 'true'
                      : e.target.value,
                })
              }
            >
              <option value="">Choose {label(name).toLowerCase()}</option>
              {(name === 'zone_id' ? zones.map((z) => [z.zone_id, z.zone_name]) : options).map(
                ([v, t]) => (
                  <option key={v} value={v}>
                    {t}
                  </option>
                ),
              )}
            </select>
          ) : (
            <input
              {...props}
              value={values[name] ?? ''}
              onChange={(e) => setValues({ ...values, [name]: e.target.value })}
            />
          )}
        </label>
      ))}
    </div>
  )
}
function Form({ title, fields, initial = {}, zones, onSave, button = 'Save', busy, children }) {
  const [values, setValues] = useState(initial)
  return (
    <section className="profile-section">
      <h2>{title}</h2>
      <form
        className="pr-form"
        onSubmit={(e) => {
          e.preventDefault()
          onSave(values)
        }}
      >
        <Fields fields={fields} values={values} setValues={setValues} zones={zones} />
        {children?.(values, setValues)}
        <button type="submit" disabled={busy}>
          {button}
        </button>
      </form>
    </section>
  )
}
function Table({ rows = [], omit = [] }) {
  if (!rows.length) return <p className="form-note">No records to display.</p>
  const keys = Object.keys(rows[0]).filter((k) => !omit.includes(k))
  return (
    <div className="pr-table-wrap">
      <table className="pr-table">
        <thead>
          <tr>
            {keys.map((k) => (
              <th key={k}>{label(k)}</th>
            ))}
          </tr>
        </thead>
        <tbody>
          {rows.map((r, i) => (
            <tr key={i}>
              {keys.map((k) => (
                <td key={k}>{display(r[k], k)}</td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
function Details({ row, omit = [] }) {
  return (
    <div className="pr-details">
      {Object.entries(row || {})
        .filter(([k]) => !omit.includes(k))
        .map(([k, v]) => (
          <div key={k}>
            <small>{label(k)}</small>
            <strong>{display(v, k)}</strong>
          </div>
        ))}
    </div>
  )
}
export function RoleStart({ onChoose }) {
  const descriptions = {
    customer: 'Shop and track your orders.',
    partner: 'Manage your business and products.',
    rider: 'Manage deliveries and earnings.',
  }
  return (
    <main className="auth-screen">
      <section className="auth-card auth-register-card">
        <Brand />
        <div className="auth-intro">
          <span className="auth-eyebrow">WELCOME TO LOCALLOOP</span>
          <h1>Your neighborhood, delivered</h1>
          <p>Choose how you want to use LocalLoop.</p>
        </div>
        <div className="pr-role-grid">
          {Object.entries(descriptions).map(([role, description]) => (
            <section key={role} className="profile-section">
              <h2>{label(role)}</h2>
              <p>{description}</p>
              <button className="auth-submit" onClick={() => onChoose(role, 'login')}>
                Login
              </button>
              <button className="auth-secondary" onClick={() => onChoose(role, 'register')}>
                Register
              </button>
            </section>
          ))}
        </div>
        <p className="auth-switch">
          <a href="/admin/reports">Admin sign-in</a>
        </p>
      </section>
    </main>
  )
}
function Brand() {
  return (
    <div className="auth-brand">
      <span className="auth-brand-mark">L</span>
      <div>
        <strong>LocalLoop</strong>
        <small>YOUR NEIGHBORHOOD, DELIVERED</small>
      </div>
    </div>
  )
}
export default function PartnerRiderArea({ role, mode, onMode, onExit }) {
  const [signed, setSigned] = useState(false),
    [checking, setChecking] = useState(true),
    [page, setPage] = useState('Home'),
    [data, setData] = useState(null),
    [zones, setZones] = useState([]),
    [error, setError] = useState(''),
    [notice, setNotice] = useState(''),
    [busy, setBusy] = useState(false),
    [edit, setEdit] = useState(null),
    [version, setVersion] = useState(0)
  const today = new Date().toISOString().slice(0, 10),
    [range, setRange] = useState({ from: today.slice(0, 4) + '-01-01', to: today }),
    [applied, setApplied] = useState(range)
  const path = '/' + role
  useEffect(() => {
    let active = true
    request('/session')
      .then((d) => {
        if (active) setSigned(d.role === role)
      })
      .catch((e) => {
        if (active) setError(e.message)
      })
      .finally(() => {
        if (active) setChecking(false)
      })
    request('/zones')
      .then((z) => {
        if (active) setZones(z)
      })
      .catch((e) => {
        if (active) setError(e.message)
      })
    return () => {
      active = false
    }
  }, [role])
  useEffect(() => {
    if (!signed) return
    let active = true
    setData(null)
    setBusy(true)
    const endpoint =
      page === 'Home'
        ? 'home'
        : page === 'Products'
          ? 'products'
          : page === 'Deliveries'
            ? 'deliveries'
            : 'performance?' + new URLSearchParams(applied)
    request(path + '/' + endpoint)
      .then((d) => {
        if (active) setData(d)
      })
      .catch((e) => {
        if (active) {
          setError(e.message)
          if (e.status === 401) setSigned(false)
        }
      })
      .finally(() => {
        if (active) setBusy(false)
      })
    return () => {
      active = false
    }
  }, [signed, page, version, applied, path])
  async function run(endpoint, values, message, after) {
    setBusy(true)
    setError('')
    setNotice('')
    try {
      await request(endpoint, values)
      setNotice(message)
      after?.()
    } catch (e) {
      setError(e.message)
      if (signed && e.status === 401) setSigned(false)
    } finally {
      setBusy(false)
    }
  }
  function act(action, values, message, after) {
    return run(path + '/actions/' + action, values, message, () => {
      after?.()
      setVersion((v) => v + 1)
    })
  }
  function changePage(p) {
    setData(null)
    setPage(p)
    setError('')
    setNotice('')
    setEdit(null)
  }
  async function logout() {
    await run('/logout', {}, 'Logged out.', () => {
      setSigned(false)
      onExit()
    })
  }
  const messages = (
    <>
      {error && (
        <div className="auth-error" role="alert">
          {error}
        </div>
      )}
      {notice && (
        <div className="auth-success" role="status">
          {notice}
        </div>
      )}
    </>
  )
  if (checking) return <main className="auth-screen">Checking your session…</main>
  if (!signed) {
    const registering = mode === 'register'
    return (
      <main className="auth-screen">
        <section className={'auth-card ' + (registering ? 'auth-register-card' : '')}>
          <Brand />
          <div className="auth-intro">
            <span className="auth-eyebrow">{label(role).toUpperCase()} ACCOUNT</span>
            <h1>{registering ? 'Create your account' : 'Sign in to your account'}</h1>
            <p>
              {role === 'partner'
                ? 'Manage your local business.'
                : 'Deliver orders in your neighborhood.'}
            </p>
          </div>
          {messages}
          <AuthForm
            key={mode}
            fields={
              registering
                ? [
                    ...account,
                    ...(role === 'rider'
                      ? [
                          field('vehicle_type', 30),
                          field('plate_no', 15),
                          field('license_no', 20),
                          zone,
                        ]
                      : []),
                  ]
                : [field('username', 30), field('password', 30, 'password')]
            }
            zones={zones}
            busy={busy}
            button={registering ? 'Register' : 'Sign In'}
            onSave={(v) =>
              run(
                path + '/' + mode,
                v,
                registering
                  ? 'Registration successful. Sign in to continue.'
                  : 'Signed in successfully.',
                () => {
                  if (registering) onMode('login')
                  else {
                    localStorage.removeItem('customerId')
                    setSigned(true)
                    setPage('Home')
                  }
                },
              )
            }
          />
          <div className="auth-divider">
            <span>LOCALLOOP ACCOUNT</span>
          </div>
          <button
            className="auth-secondary"
            onClick={() => {
              setError('')
              setNotice('')
              onMode(registering ? 'login' : 'register')
            }}
          >
            {registering ? 'Already registered? Sign in' : 'Create an account'}
          </button>
          <button className="auth-secondary pr-back" onClick={onExit}>
            Back to account selection
          </button>
        </section>
      </main>
    )
  }
  const b = role === 'partner' && page === 'Home' ? data?.business?.[0] : null,
    r = role === 'rider' && page === 'Home' ? data?.[0] : null
  const pages =
    role === 'partner' ? ['Home', 'Products', 'Performance'] : ['Home', 'Deliveries', 'Performance']
  return (
    <div className="app">
      <aside className="sidebar">
        <div className="logo">
          <h2>LocalLoop</h2>
          <span>YOUR NEIGHBORHOOD, DELIVERED</span>
        </div>
        <nav>
          {pages.map((p) => (
            <button key={p} className={page === p ? 'active' : ''} onClick={() => changePage(p)}>
              {p}
            </button>
          ))}
        </nav>
        <div className="help">
          <strong>{label(role)} account</strong>
          <p>Manage your own records.</p>
          <button className="secondary-button" onClick={logout} disabled={busy}>
            Logout
          </button>
        </div>
      </aside>
      <div className="main">
        <header className="header">
          <span>{label(role)} account</span>
          <div>
            <strong>{label(role)} dashboard</strong>
          </div>
        </header>
        <main className="content pr-content">
          <h1>{page === 'Home' ? `${label(role)} dashboard` : page}</h1>
          {messages}
          {busy && <p>Loading / saving database information…</p>}
          {page === 'Home' && data && role === 'partner' && (
            <>
              <section className="profile-section">
                <h2>Welcome, {data.name?.[0]?.first_name}</h2>
                {b ? (
                  <>
                    <span className="pr-status">{b.status}</span>
                    <Details row={b} omit={['business_id', 'zone_id', 'status']} />
                    <h3>Business phones</h3>
                    {data.phones.length ? (
                      data.phones.map((p) => <p key={p.phone}>{p.phone}</p>)
                    ) : (
                      <p>No phone numbers yet.</p>
                    )}
                  </>
                ) : (
                  <p>Register your business to get started.</p>
                )}
              </section>
              {(!b || b.status === 'Rejected') && (
                <Form
                  key={'register' + version}
                  title={b ? 'Register business again' : 'Register business'}
                  fields={businessFields}
                  initial={{ business_type: 'Restaurant' }}
                  zones={zones}
                  busy={busy}
                  button="Submit for approval"
                  onSave={(v) => act('business-register', v, 'Business submitted for approval.')}
                >
                  {(v, set) => (
                    <Fields
                      fields={
                        v.business_type === 'Pharmacy'
                          ? [field('pharmacy_type', 50)]
                          : [field('cuisine_type', 50), field('food_category', 50)]
                      }
                      values={v}
                      setValues={set}
                    />
                  )}
                </Form>
              )}
              {b && (
                <Form
                  key={'update' + version}
                  title="Update business information"
                  fields={[...hours, field('link_website', 255, 'url', false), phone]}
                  initial={{
                    opening_hour: String(b.opening_hour || '').slice(0, 5),
                    closing_hour: String(b.closing_hour || '').slice(0, 5),
                    link_website: b.link_website || '',
                  }}
                  busy={busy}
                  onSave={(v) => act('business-update', v, 'Business information updated.')}
                />
              )}
            </>
          )}
          {page === 'Home' && r && (
            <section className="profile-section">
              <h2>Welcome, {r.rider_name}</h2>
              <Details row={r} omit={['rider_id', 'is_available']} />
              <p>
                Availability: <strong>{r.is_available ? 'Available' : 'Unavailable'}</strong>
              </p>
              <button
                disabled={busy}
                onClick={() =>
                  act('availability', { is_available: !r.is_available }, 'Availability updated.')
                }
              >
                {r.is_available ? 'Go unavailable' : 'Go available'}
              </button>
            </section>
          )}
          {page === 'Products' && Array.isArray(data) && (
            <>
              <Form
                key={`${edit?.product_id || 'new'}-${version}`}
                title={edit ? 'Edit product' : 'Add product'}
                fields={productFields}
                initial={edit ? { ...edit, name: edit.product_name } : { is_available: true }}
                busy={busy}
                onSave={(v) => act('product-save', v, 'Product saved.', () => setEdit(null))}
              />
              {edit && (
                <button className="secondary-button" onClick={() => setEdit(null)}>
                  Cancel editing
                </button>
              )}
              <section className="profile-section">
                <h2>My products</h2>
                {!data.length && <p>No products yet.</p>}
                <div className="pr-product-grid">
                  {data.map((p) => (
                    <section className="pr-product" key={p.product_id}>
                      <h3>{p.product_name}</h3>
                      <span className="pr-status">{p.is_available ? 'Available' : 'Inactive'}</span>
                      <Details row={p} omit={['product_id', 'product_name', 'is_available']} />
                      <div className="pr-actions">
                        <button
                          className="secondary-button"
                          onClick={() => {
                            setEdit(p)
                            window.scrollTo({ top: 0, behavior: 'smooth' })
                          }}
                        >
                          Edit
                        </button>
                        <button
                          className="secondary-button"
                          disabled={busy}
                          onClick={() => {
                            if (
                              !p.is_available ||
                              window.confirm(
                                'Deactivate this product? Customers will no longer be able to order it.',
                              )
                            )
                              act(
                                'product-status',
                                { product_id: p.product_id, is_available: !p.is_available },
                                'Product status updated.',
                              )
                          }}
                        >
                          {p.is_available ? 'Deactivate' : 'Reactivate'}
                        </button>
                      </div>
                      <Promotion
                        key={`${p.product_id}-${version}`}
                        product={p}
                        busy={busy}
                        onSave={(amount) =>
                          act(
                            'promotion',
                            { product_id: p.product_id, discount_amount: amount },
                            'Promotion updated.',
                          )
                        }
                      />
                    </section>
                  ))}
                </div>
              </section>
            </>
          )}
          {page === 'Deliveries' && Array.isArray(data) && (
            <section className="profile-section">
              <h2>My active deliveries</h2>
              {!data.length && <p>No active deliveries.</p>}
              {data.map((d) => (
                <section className="pr-product" key={d.delivery_id}>
                  <h3>
                    {d.business_name} → {d.customer_name}
                  </h3>
                  <div className="pr-journey">
                    <span className="done">Assigned</span>
                    <span className={d.status === 'Picked Up' ? 'done' : ''}>Picked Up</span>
                    <span>Delivered</span>
                  </div>
                  <Details
                    row={d}
                    omit={['delivery_id', 'suborder_id', 'business_name', 'customer_name']}
                  />
                  <button
                    className="secondary-button"
                    disabled={busy}
                    onClick={() => {
                      if (
                        window.confirm(
                          d.status === 'Assigned'
                            ? 'Confirm you collected the order from the business?'
                            : 'Confirm you handed the order to the customer?',
                        )
                      )
                        act(
                          d.status === 'Assigned' ? 'pickup' : 'deliver',
                          { delivery_id: d.delivery_id },
                          'Delivery status updated.',
                        )
                    }}
                  >
                    {d.status === 'Assigned' ? 'Mark Picked Up' : 'Mark Delivered'}
                  </button>
                </section>
              ))}
            </section>
          )}
          {page === 'Performance' && (
            <>
              <section className="profile-section">
                <h2>Report period</h2>
                <form
                  className="pr-form"
                  onSubmit={(e) => {
                    e.preventDefault()
                    if (range.from > range.to) {
                      setError('Start date must be before end date.')
                      return
                    }
                    setError('')
                    setApplied({ ...range })
                  }}
                >
                  <Fields
                    fields={[field('from', 10, 'date'), field('to', 10, 'date')]}
                    values={range}
                    setValues={setRange}
                  />
                  <button type="submit" disabled={busy}>
                    View report
                  </button>
                </form>
              </section>
              {data && (
                <>
                  {role === 'partner' ? (
                    <section className="profile-section">
                      <h2>Revenue by product</h2>
                      <Table rows={data.sales} omit={['product_id']} />
                    </section>
                  ) : (
                    <>
                      <section className="profile-section">
                        <h2>My earnings</h2>
                        <Details row={data.earnings?.[0]} />
                        <p>
                          Average delivery time (completed deliveries assigned in this period):{' '}
                          {averageTime(data.history ?? [])}
                        </p>
                      </section>
                      <section className="profile-section">
                        <h2>Delivery history</h2>
                        <Table rows={data.history} omit={['delivery_id']} />
                      </section>
                    </>
                  )}
                  <section className="profile-section">
                    <h2>Customer ratings (all time)</h2>
                    <Details row={data.ratings?.[0]} />
                  </section>
                </>
              )}
            </>
          )}
        </main>
      </div>
    </div>
  )
}
function averageTime(history) {
  const times = history
    .filter((d) => d.status === 'Delivered' && d.tracking_time != null)
    .map((d) => Number(d.tracking_time))
  return times.length
    ? `${(times.reduce((a, b) => a + b, 0) / times.length).toFixed(1)} minutes`
    : 'No completed deliveries'
}
function AuthForm({ fields, zones, busy, button, onSave }) {
  const [values, setValues] = useState({})
  return (
    <form
      className="auth-form"
      onSubmit={(e) => {
        e.preventDefault()
        onSave(values)
      }}
    >
      <Fields fields={fields} values={values} setValues={setValues} zones={zones} />
      <button className="auth-submit" disabled={busy}>
        {button}
      </button>
    </form>
  )
}
function Promotion({ product, busy, onSave }) {
  const [amount, setAmount] = useState(product.discount_amount || 0)
  return (
    <form
      className="pr-form"
      onSubmit={(e) => {
        e.preventDefault()
        onSave(amount)
      }}
    >
      <label>
        Discount amount (EGP)
        <input
          type="number"
          min="0"
          max={Math.floor(Number(product.price) * 50) / 100}
          step="0.01"
          required
          value={amount}
          onChange={(e) => setAmount(e.target.value)}
        />
      </label>
      <div className="pr-actions">
        <button type="submit" disabled={busy}>
          Set promotion
        </button>
        <button
          type="button"
          className="secondary-button"
          disabled={busy}
          onClick={() => onSave(0)}
        >
          Remove promotion
        </button>
      </div>
    </form>
  )
}
