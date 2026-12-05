import { useState } from 'react'
import { Page, Table } from './GovernanceControls'
import { useGovernance } from './governanceApi'

const profile = [['Business', 'businessName'], ['Type', 'businessType'], ['Zone', 'zoneName'], ['Partner', 'partnerName']]

export function PendingApprovals() {
    const state = useGovernance('/businesses/pending')
    async function review(row, approve) {
        if (!approve && !window.confirm('Reject the registration for ' + row.businessName + '? The partner will see it as rejected.')) return
        await state.save('/businesses/' + row.businessId + (approve ? '/approve' : '/reject'), undefined,
            row.businessName + (approve ? ' was approved.' : ' was rejected.'))
    }
    const actions = row => <div className="gov-actions">
        <button onClick={() => review(row, true)} disabled={state.saving}>Approve</button>
        <button onClick={() => review(row, false)} disabled={state.saving}>Reject</button>
    </div>
    return <Page title="Pending approvals" state={state}>{state.data[0] &&
        <Table rows={state.data[0]} id="businessId" columns={[...profile, ['Decision', actions]]} empty="No pending business registrations." />}
    </Page>
}

export function Businesses({ superAdmin }) {
    const [status, setStatus] = useState('')
    const [type, setType] = useState('')
    const [selected, setSelected] = useState(null)
    const state = useGovernance('/businesses?' + new URLSearchParams({ status, type }))
    const rows = state.data[0]
    const business = rows?.find(row => row.businessId === selected && row.status === 'Active')
    async function suspend(event) {
        event.preventDefault()
        const reason = new FormData(event.currentTarget).get('reason').trim()
        if (!reason || !window.confirm('Suspend ' + business.businessName + '? Its products will be disabled. Unstarted deliveries may be cancelled and payments refunded.')) return
        if (await state.save('/businesses/' + selected + '/suspend', { reason }, business.businessName + ' was suspended.')) setSelected(null)
    }
    function action(row) {
        if (row.status === 'Active') return <button disabled={state.saving} onClick={() => setSelected(row.businessId)}>Suspend</button>
        if (row.status === 'Suspended') return <button disabled={state.saving} onClick={() => state.save('/businesses/' + row.businessId + '/reinstate', undefined, row.businessName + ' was reinstated.')}>Reinstate</button>
        return '—'
    }
    const columns = [...profile, ['Status', 'status'], ['Opens', 'openingHour'], ['Closes', 'closingHour'], ['Suspension reason', 'suspensionReason']]
    if (superAdmin) columns.push(['Action', action])
    return <Page title="Businesses" state={state}>
        <div className="gov-fields">
            <label>Status<select value={status} onChange={e => { setStatus(e.target.value); setSelected(null) }}>
                <option value="">All statuses</option>{['Pending', 'Active', 'Suspended', 'Rejected'].map(s => <option key={s}>{s}</option>)}
            </select></label>
            <label>Type<select value={type} onChange={e => { setType(e.target.value); setSelected(null) }}>
                <option value="">All types</option><option>Restaurant</option><option>Pharmacy</option>
            </select></label>
        </div>
        {superAdmin && business && <form key={selected} onSubmit={suspend}><h2>Suspend {business.businessName}</h2>
            <label>Suspension reason<input name="reason" required pattern=".*\S.*" maxLength={255} /></label>
            <div className="gov-actions"><button disabled={state.saving}>Confirm suspension</button><button type="button" onClick={() => setSelected(null)}>Cancel</button></div>
        </form>}
        {rows && <Table rows={rows} columns={columns} id="businessId" empty="No businesses match these filters." />}
    </Page>
}
