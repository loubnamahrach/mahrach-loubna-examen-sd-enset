export default function Message({ message }) {
  if (!message) return null
  return <p className={message.error ? 'notice error' : 'notice'}>{message.text}</p>
}
