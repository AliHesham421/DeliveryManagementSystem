export default function StatusTag({ status }) {
  if (status === 'Delivered') return <span className="co-tag good">{status}</span>
  if (status === 'Cancelled') return <span className="co-tag bad">{status}</span>
  return <span className="co-tag warn">{status}</span>
}
