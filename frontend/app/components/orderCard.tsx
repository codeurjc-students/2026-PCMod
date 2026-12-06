import { Link } from "react-router";
import type OrderDTO from "~/dtos/OrderDTO";
import { formatDate } from "~/utils/date-utils";

export default function OrderCard({ order }: Readonly<{ order: OrderDTO }>) {

  const formattedDate = formatDate(order.createdAt);

  return (
    <div className="order-card">
      <Link to={`/orders/${order.id}`} className="order-card-link">
        <div className="order-information">
          <h3 id={`order-${order.id}-title`}>Pedido #{order.id}-{formattedDate}-{order.userUsername}</h3>
          <h4 id={`order-${order.id}-user`}>Cliente: {order.userUsername}</h4>
          <h4 id={`order-${order.id}-date`}>Fecha de compra: {formattedDate}</h4>
          <h4 id={`order-${order.id}-address`}>Dirección de entrega: {order.shippingAddress}</h4>
          <h4 id={`order-${order.id}-status`}>Estado: {order.status}</h4>
          <h4 id={`order-${order.id}-total`}>Total: {order.totalPrice} €</h4>
        </div>
      </Link>
    </div>
  );
}
