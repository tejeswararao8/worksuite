export default function Container({ as: Tag = 'div', className = '', children, ...rest }) {
  return <Tag className={`ws-container ${className}`.trim()} {...rest}>{children}</Tag>;
}