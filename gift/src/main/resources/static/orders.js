const API = 'http://localhost:8084/api';

document.addEventListener('DOMContentLoaded', () => {
    loadOrders();

    // Kiểm tra payment result từ VNPay callback
    const urlParams = new URLSearchParams(window.location.search);
    const paymentStatus = urlParams.get('payment');
    const orderId = urlParams.get('orderId');

    if (paymentStatus === 'success' && orderId) {
        // Xóa params khỏi URL ngay
        window.history.replaceState({}, document.title, window.location.pathname);

        // Gọi API để cập nhật trạng thái đơn hàng
        confirmPaymentSuccess(orderId);
    } else if (paymentStatus === 'failed') {
        showToast('❌ Thanh toán thất bại! Vui lòng thử lại.', 'error');
        window.history.replaceState({}, document.title, window.location.pathname);
    } else if (paymentStatus === 'error') {
        showToast('⚠️ Lỗi xác thực thanh toán!', 'error');
        window.history.replaceState({}, document.title, window.location.pathname);
    }
});

async function api(endpoint, options = {}) {
    try {
        const res = await fetch(`${API}${endpoint}`, {
            headers: { 'Content-Type': 'application/json' },
            ...options
        });
        const data = await res.json();
        if (!res.ok) throw new Error(data.message || 'Lỗi');
        return data;
    } catch (error) {
        showToast(error.message, 'error');
        throw error;
    }
}

async function loadOrders() {
    const userId = document.getElementById('userIdFilter').value || 1;
    showLoading();

    try {
        const res = await api(`/order-gifts/user/${userId}`);
        displayOrders(res.data);
    } finally {
        hideLoading();
    }
}

function displayOrders(orders) {
    const container = document.getElementById('ordersContainer');

    if (!orders.length) {
        container.innerHTML = '<p style="text-align:center;color:var(--text-light)">Không có đơn hàng nào</p>';
        return;
    }

    container.innerHTML = orders.map(order => `
        <div class="order-card">
            <div class="order-header">
                <div class="order-id">Đơn hàng #${order.orderGiftId}</div>
                <div class="order-status status-${order.status.toLowerCase()}">${getStatusText(order.status)}</div>
            </div>
            
            <div class="order-info">
                <div class="info-item">
                    <div class="info-label">Người nhận</div>
                    <div>${order.recipientName}</div>
                </div>
                <div class="info-item">
                    <div class="info-label">Số điện thoại</div>
                    <div>${order.recipientPhone}</div>
                </div>
                <div class="info-item">
                    <div class="info-label">Địa chỉ</div>
                    <div>${order.recipientAddress}</div>
                </div>
                <div class="info-item">
                    <div class="info-label">Ngày tạo đơn</div>
                    <div>${formatDate(order.createAt)}</div>
                </div>
                <div class="info-item">
                    <div class="info-label">Ngày giao dự kiến</div>
                    <div>${formatDate(order.deliveryDate)}</div>
                </div>
            </div>
            
            ${order.message ? `
                <div style="margin: 1rem 0; padding: 1rem; background: var(--bg-light); border-radius: 0.5rem;">
                    <strong>Lời nhắn:</strong> "${order.message}"
                </div>
            ` : ''}
            
            ${order.items && order.items.length ? `
                <div class="order-items">
                    <h4 style="margin-bottom: 1rem;">Sách trong đơn:</h4>
                    ${order.items.map(item => `
                        <div class="order-item">
                            <img src="${item.bookCoverImageURL || 'https://via.placeholder.com/80'}" 
                                 alt="${item.bookTitle}" class="item-image">
                            <div class="item-info">
                                <div class="item-title">${item.bookTitle}</div>
                                <div class="item-author">${item.bookAuthor || 'N/A'}</div>
                                <div>Số lượng: ${item.quantity}</div>
                            </div>
                            <div class="item-price">${formatMoney(item.subtotal)}</div>
                        </div>
                    `).join('')}
                </div>
            ` : ''}
            
            <div class="order-total">
                <span>Tổng cộng:</span>
                <span>${formatMoney(order.totalAmount)}</span>
            </div>
            
            <div class="order-actions">
                <button class="btn" onclick="viewOrderDetail(${order.orderGiftId})">Xem chi tiết</button>
                ${order.status === 'PENDING' ? `
                    <button class="btn btn-primary" onclick="payOrder(${order.orderGiftId})">Thanh toán</button>
                    <button class="btn" style="background: var(--danger); color: white;" onclick="cancelOrder(${order.orderGiftId})">Hủy đơn</button>
                ` : ''}
            </div>
        </div>
    `).join('');
}

async function payOrder(orderId) {
    openPaymentModal(orderId);
}

async function cancelOrder(orderId) {
    if (!confirm('Bạn có chắc muốn hủy đơn hàng này?')) return;

    showLoading();
    try {
        await api(`/order-gifts/${orderId}`, { method: 'DELETE' });
        showToast('Đã hủy đơn hàng', 'success');
        loadOrders();
    } finally {
        hideLoading();
    }
}

// Payment
function openPaymentModal(orderId) {
    const modal = document.getElementById('paymentModal');
    const content = document.getElementById('paymentContent');

    content.innerHTML = `
        <div class="payment-method">
            <div class="payment-option" onclick="selectPayment('VNPAY', ${orderId})">
                <h3>💳 VNPay QR Code</h3>
                <p>Quét mã QR để thanh toán</p>
            </div>
            <div class="payment-option" onclick="selectPayment('BANK_TRANSFER', ${orderId})">
                <h3>🏦 Chuyển khoản</h3>
                <p>Chuyển khoản ngân hàng</p>
            </div>
            <div class="payment-option" onclick="selectPayment('COD', ${orderId})">
                <h3>💵 COD</h3>
                <p>Thanh toán khi nhận hàng</p>
            </div>
        </div>
    `;

    modal.classList.add('show');
}

async function selectPayment(method, orderId) {
    if (method === 'VNPAY') {
        await processVNPay(orderId);
    } else {
        await processPayment(orderId, method);
    }
}

async function processVNPay(orderId) {
    showLoading();
    try {
        // Gọi Gift Service để tạo VNPay payment URL
        // Gift Service sẽ gọi Payment Service (port 8080)
        const vnpayRes = await api('/gift-payments/vnpay/create', {
            method: 'POST',
            body: JSON.stringify({ orderGiftId: orderId })
        });

        const paymentData = vnpayRes.data;

        console.log('Payment Data:', paymentData);

        // Kiểm tra có URL từ VNPay không (response trả về "url" chữ thường)
        const vnpayUrl = paymentData.url || paymentData.URL;

        if (vnpayUrl) {
            // Mở tab mới với URL thanh toán VNPay
            showToast('Đang chuyển đến trang thanh toán VNPay...', 'success');
            closePayment();
            window.open(vnpayUrl, '_blank');
        } else {
            throw new Error('Không nhận được URL thanh toán từ VNPay');
        }
    } catch (error) {
        showToast('Lỗi tạo thanh toán VNPay: ' + error.message, 'error');
    } finally {
        hideLoading();
    }
}

async function confirmVNPay(orderId, transactionId) {
    showLoading();
    try {
        await api('/payments/vnpay/simulate-success', {
            method: 'POST',
            body: JSON.stringify({ orderGiftId: orderId, transactionId: transactionId })
        });

        showToast('Thanh toán thành công!', 'success');
        closePayment();
        loadOrders();
    } finally {
        hideLoading();
    }
}

async function processPayment(orderId, method) {
    showLoading();
    try {
        const txnId = 'TXN-' + Date.now();

        const paymentRes = await api('/payments', {
            method: 'POST',
            body: JSON.stringify({
                orderGiftId: orderId,
                paymentMethod: method,
                transactionId: txnId
            })
        });

        await api(`/payments/${paymentRes.data.paymentId}/process`, {
            method: 'POST'
        });

        showToast('Thanh toán thành công!', 'success');
        closePayment();
        loadOrders();
    } finally {
        hideLoading();
    }
}

function closePayment() {
    document.getElementById('paymentModal').classList.remove('show');
}

// View Order Detail
async function viewOrderDetail(orderId) {
    showLoading();
    try {
        const res = await api(`/order-gifts/${orderId}`);
        const order = res.data;

        const modal = document.getElementById('detailModal');
        const content = document.getElementById('detailContent');

        content.innerHTML = `
            <div class="detail-section">
                <div class="detail-header">
                    <h3>Đơn hàng #${order.orderGiftId}</h3>
                    <div class="order-status status-${order.status.toLowerCase()}">${getStatusText(order.status)}</div>
                </div>
                
                <div class="detail-grid">
                    <div class="detail-card">
                        <h4>📦 Thông tin đơn hàng</h4>
                        <div class="detail-item">
                            <span class="detail-label">Mã đơn:</span>
                            <span class="detail-value">#${order.orderGiftId}</span>
                        </div>
                        <div class="detail-item">
                            <span class="detail-label">Ngày tạo:</span>
                            <span class="detail-value">${formatDate(order.createAt)}</span>
                        </div>
                        <div class="detail-item">
                            <span class="detail-label">Ngày giao dự kiến:</span>
                            <span class="detail-value">${formatDate(order.deliveryDate)}</span>
                        </div>
                        <div class="detail-item">
                            <span class="detail-label">Phương thức giao:</span>
                            <span class="detail-value">${getDeliveryMethodText(order.deliveryMethod)}</span>
                        </div>
                        ${order.paidAt ? `
                            <div class="detail-item">
                                <span class="detail-label">Ngày thanh toán:</span>
                                <span class="detail-value">${formatDate(order.paidAt)}</span>
                            </div>
                        ` : ''}
                        ${order.paymentMethod ? `
                            <div class="detail-item">
                                <span class="detail-label">Phương thức thanh toán:</span>
                                <span class="detail-value">${getPaymentMethodText(order.paymentMethod)}</span>
                            </div>
                        ` : ''}
                    </div>
                    
                    <div class="detail-card">
                        <h4>👤 Thông tin người nhận</h4>
                        <div class="detail-item">
                            <span class="detail-label">Họ tên:</span>
                            <span class="detail-value">${order.recipientName}</span>
                        </div>
                        <div class="detail-item">
                            <span class="detail-label">Số điện thoại:</span>
                            <span class="detail-value">${order.recipientPhone}</span>
                        </div>
                        <div class="detail-item">
                            <span class="detail-label">Địa chỉ:</span>
                            <span class="detail-value">${order.recipientAddress}</span>
                        </div>
                    </div>
                </div>
                
                ${order.giftPackage ? `
                    <div class="detail-card">
                        <h4>🎁 Gói quà tặng</h4>
                        <div class="gift-package-detail">
                            <img src="${order.giftPackage.imageURL || 'https://via.placeholder.com/100'}" 
                                 alt="${order.giftPackage.packageName}" class="gift-package-image">
                            <div class="gift-package-info">
                                <h5>${order.giftPackage.packageName}</h5>
                                <p>${order.giftPackage.description || ''}</p>
                                <div class="gift-package-items">
                                    <span>📦 ${order.giftPackage.giftBox}</span>
                                    <span>💌 ${order.giftPackage.greetingCard}</span>
                                    <span>📄 ${order.giftPackage.paperType}</span>
                                </div>
                                <div class="gift-package-price">Phí gói quà: ${formatMoney(order.giftPackage.packageFee)}</div>
                            </div>
                        </div>
                    </div>
                ` : ''}
                
                ${order.message ? `
                    <div class="detail-card">
                        <h4>💬 Lời nhắn</h4>
                        <div class="message-box">"${order.message}"</div>
                    </div>
                ` : ''}
                
                ${order.orderGiftDetails && order.orderGiftDetails.length ? `
                    <div class="detail-card">
                        <h4>📚 Sách trong đơn</h4>
                        <div class="detail-books">
                            ${order.orderGiftDetails.map(detail => `
                                <div class="detail-book-item">
                                    <img src="${detail.book.coverImageURL || 'https://via.placeholder.com/80'}" 
                                         alt="${detail.book.title}" class="detail-book-image">
                                    <div class="detail-book-info">
                                        <h5>${detail.book.title}</h5>
                                        <p class="book-author">${detail.book.author || 'N/A'}</p>
                                        <p class="book-category">${detail.book.category || ''}</p>
                                        <div class="book-price-qty">
                                            <span>Đơn giá: ${formatMoney(detail.unitPrice)}</span>
                                            <span>x ${detail.quantity}</span>
                                        </div>
                                    </div>
                                    <div class="detail-book-subtotal">
                                        ${formatMoney(detail.subtotal)}
                                    </div>
                                </div>
                            `).join('')}
                        </div>
                    </div>
                ` : ''}
                
                <div class="detail-card">
                    <h4>💰 Chi tiết thanh toán</h4>
                    <div class="payment-breakdown">
                        <div class="payment-row">
                            <span>Tổng tiền sách:</span>
                            <span>${formatMoney(calculateBooksTotal(order.orderGiftDetails))}</span>
                        </div>
                        ${order.giftWrapFee ? `
                            <div class="payment-row">
                                <span>Phí gói quà:</span>
                                <span>${formatMoney(order.giftWrapFee)}</span>
                            </div>
                        ` : ''}
                        ${order.shippingFee ? `
                            <div class="payment-row">
                                <span>Phí vận chuyển:</span>
                                <span>${formatMoney(order.shippingFee)}</span>
                            </div>
                        ` : ''}
                        <div class="payment-row payment-total">
                            <span>Tổng cộng:</span>
                            <span>${formatMoney(order.totalAmount)}</span>
                        </div>
                    </div>
                </div>
                
                <div class="detail-actions">
                    ${order.status === 'PENDING' ? `
                        <button class="btn btn-primary" onclick="closeDetail(); payOrder(${order.orderGiftId})">
                            Thanh toán ngay
                        </button>
                        <button class="btn" style="background: var(--danger); color: white;" 
                                onclick="closeDetail(); cancelOrder(${order.orderGiftId})">
                            Hủy đơn
                        </button>
                    ` : ''}
                    <button class="btn" onclick="closeDetail()">Đóng</button>
                </div>
            </div>
        `;

        modal.classList.add('show');
    } finally {
        hideLoading();
    }
}

function closeDetail() {
    document.getElementById('detailModal').classList.remove('show');
}

function calculateBooksTotal(details) {
    if (!details || !details.length) return 0;
    return details.reduce((sum, detail) => sum + (detail.subtotal || 0), 0);
}

function getDeliveryMethodText(method) {
    const map = {
        'STANDARD': 'Giao hàng tiêu chuẩn',
        'EXPRESS': 'Giao hàng nhanh',
        'SAME_DAY': 'Giao trong ngày'
    };
    return map[method] || method;
}

function getPaymentMethodText(method) {
    const map = {
        'VNPAY': 'VNPay',
        'BANK_TRANSFER': 'Chuyển khoản ngân hàng',
        'COD': 'Thanh toán khi nhận hàng',
        'CREDIT_CARD': 'Thẻ tín dụng'
    };
    return map[method] || method;
}

// Utilities
function formatMoney(amount) {
    return new Intl.NumberFormat('vi-VN').format(amount || 0) + '₫';
}

function formatDate(dateStr) {
    if (!dateStr) return 'N/A';

    // Parse date và chuyển sang múi giờ Việt Nam (GMT+7)
    const date = new Date(dateStr);

    return new Intl.DateTimeFormat('vi-VN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        timeZone: 'Asia/Ho_Chi_Minh'
    }).format(date);
}

function getStatusText(status) {
    const map = {
        'PENDING': 'Chờ xử lý',
        'PAID': 'Đã thanh toán',
        'CONFIRMED': 'Đã xác nhận',
        'SHIPPING': 'Đang giao',
        'DELIVERED': 'Đã giao',
        'CANCELLED': 'Đã hủy'
    };
    return map[status] || status;
}

function showToast(message, type = 'success') {
    const toast = document.getElementById('toast');
    toast.textContent = message;
    toast.className = `toast ${type} show`;
    setTimeout(() => toast.classList.remove('show'), 3000);
}

function showLoading() {
    document.getElementById('loading').classList.add('show');
}

function hideLoading() {
    document.getElementById('loading').classList.remove('show');
}


async function confirmPaymentSuccess(orderId) {
    try {
        showLoading();

        // Gọi API để cập nhật trạng thái
        await api('/gift-payments/confirm-payment', {
            method: 'POST',
            body: JSON.stringify({ orderGiftId: parseInt(orderId) })
        });

        showToast('✅ Thanh toán thành công! Đơn hàng #' + orderId, 'success');

        // Reload orders để hiển thị trạng thái mới
        setTimeout(() => loadOrders(), 500);

    } catch (error) {
        showToast('⚠️ Lỗi cập nhật trạng thái: ' + error.message, 'error');
    } finally {
        hideLoading();
    }
}
