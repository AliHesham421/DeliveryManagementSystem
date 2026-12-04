import { CustomerSelect, Page, Table } from './GovernanceControls'
import { useGovernance } from './governanceApi'

export default function Blacklist() {
    const state = useGovernance('/blacklist', '/customers?purpose=blacklist')
    const [rows, customers] = state.data
    async function blacklist(event) {
        event.preventDefault()
        const form = event.currentTarget
        const fields = new FormData(form)
        const customer = customers.find(c => c.customerId === Number(fields.get('customerId')))
        if (!window.confirm('Blacklist ' + customer.customerName + '? This restricts their account, cancels eligible orders and affects their unused vouchers.')) return
        if (await state.save('/blacklist', { customerId: customer.customerId, reason: fields.get('reason').trim() }, customer.customerName + ' was blacklisted.')) form.reset()
    }
    const lift = row => row.canLift ? <button disabled={state.saving} onClick={() => state.save('/blacklist/' + row.customerId + '/lift', undefined, 'Blacklist lifted for ' + row.customerName + '.')}>Lift blacklist</button> : 'Only the issuing admin can lift'
    return <Page title="Blacklist" state={state}>{rows && <>
        <form onSubmit={blacklist}><h2>Blacklist a customer</h2>{customers.length ? <>
            <div className="gov-fields"><CustomerSelect customers={customers} /><label>Reason<input name="reason" required pattern=".*\S.*" maxLength={255} /></label></div>
            <button disabled={state.saving}>Blacklist customer</button>
        </> : <p>No eligible customers in your scope.</p>}</form>
        <h2>Blacklisted customers</h2><Table rows={rows} id="customerId" empty="No blacklisted customers in your scope."
            columns={[['Customer', 'customerName'], ['Reason', 'reason'], ['Blacklisted by', 'blacklistedBy'], ['Action', lift]]} />
    </>}</Page>
}
