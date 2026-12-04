export function Page({ title, state, children }) {
    return <section className="gov-page" aria-label={title}>
        <header><h1>{title}</h1><button type="button" onClick={state.refresh} disabled={state.loading || state.saving}>Refresh</button></header>
        {state.feedback.success && <p className="gov-success" role="status">{state.feedback.success}</p>}
        {state.feedback.error && <p className="gov-error" role="alert">{state.feedback.error}</p>}
        {state.error && <p className="gov-error" role="alert">{state.error} Use Refresh to reload this page.</p>}
        {state.loading && <p role="status">Loading…</p>}
        {children}
    </section>
}

export function Table({ rows = [], columns, id, empty }) {
    if (!rows.length) return <p className="gov-empty">{empty}</p>
    return <div className="gov-scroll"><table><thead><tr>
        {columns.map(([title]) => <th scope="col" key={title}>{title}</th>)}
    </tr></thead><tbody>{rows.map(row => <tr key={row[id]}>
        {columns.map(([title, value]) => <td key={title}>{typeof value === 'function' ? value(row) : row[value] || '—'}</td>)}
    </tr>)}</tbody></table></div>
}

export function CustomerSelect({ customers }) {
    return <label>Customer<select name="customerId" required defaultValue="">
        <option value="">Choose a customer</option>
        {customers.map(c => <option key={c.customerId} value={c.customerId}>{c.customerName} ({c.username})</option>)}
    </select></label>
}
