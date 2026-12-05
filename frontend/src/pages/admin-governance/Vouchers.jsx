import { useState } from 'react'
import { CustomerSelect, Page, Table } from './GovernanceControls'
import { today, useGovernance } from './governanceApi'

export default function Vouchers() {
    const state = useGovernance('/vouchers/active', '/customers?purpose=voucher')
    const [percentage, setPercentage] = useState(true)
    const [rows, customers] = state.data
    async function issue(event) {
        event.preventDefault()
        const form = event.currentTarget
        const fields = Object.fromEntries(new FormData(form))
        const customer = customers.find(c => c.customerId === Number(fields.customerId))
        const data = { ...fields, customerId: customer.customerId, percentage }
        if (await state.save('/vouchers', data, 'Voucher ' + fields.promoCode.trim() + ' issued to ' + customer.customerName + '.')) {
            form.reset()
            setPercentage(true)
        }
    }
    return <Page title="Vouchers" state={state}>{rows && <>
        <form onSubmit={issue}><h2>Issue a voucher</h2>{customers.length ? <>
            <div className="gov-fields"><CustomerSelect customers={customers} />
                <label>Voucher code<input name="promoCode" maxLength={30} required /></label>
                <label>Discount type<select value={percentage ? 'percent' : 'fixed'} onChange={e => setPercentage(e.target.value === 'percent')}>
                    <option value="percent">Percentage</option><option value="fixed">Fixed amount (EGP)</option>
                </select></label>
                <label>{percentage ? 'Percentage' : 'Amount (EGP)'}<input name="amount" type="number" step="0.01" min={percentage ? 1 : 0.01} max={percentage ? 100 : 99999999.99} required /></label>
                <label>Expiry date<input type="date" name="expiryDate" min={today()} required /></label>
            </div><button disabled={state.saving}>Issue voucher</button>
        </> : <p>No eligible customers.</p>}</form>
        <h2>Active vouchers</h2><Table rows={rows} id="voucherId" empty="No active vouchers."
            columns={[['Code', 'promoCode'], ['Customer', 'customerName'], ['Discount', v => v.percentage ? v.amount + '%' : Number(v.amount).toFixed(2) + ' EGP'], ['Expires', 'expiryDate']]} />
    </>}</Page>
}
