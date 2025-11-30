const API = 'http://localhost:8084/api';
let cart = [];
let allBooks = [];
let allPackages = [];
let selectedPackage = null;

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    loadPackages();
    loadBooks();
    loadPackagesForSelect();
    setupEventListeners();
    updateCart();
});

function setupEventListeners() {
    document.getElementById('searchBook').addEventListener('input', searchBooks);
    document.getElementById('checkoutForm').addEventListener('submit', handleCheckout);
    document.getElementById('giftPackageSelect').addEventListener('change', updateSummary);
}

// API Calls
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

// Load Data
async function loadBooks() {
    showLoading();
    try {
        const res = await api('/books');
        allBooks = res.data;
        displayBooks(allBooks);
    } finally {
        hideLoading();
    }
}

async function loadPackages() {
    try {
        const res = await api('/gift-packages');
        allPackages = res.data;
        displayPackages(res.data);
    } catch (error) { }
}

async function loadPackagesForSelect() {
    try {
        const res = await api('/gift-packages');
        allPackages = res.data;
        populatePackageSelect(res.data);
    } catch (error) { }
}

function displayBooks(books) {
    const container = document.getElementById('booksContainer');
    if (!books.length) {
        container.innerHTML = '<p style="text-align:center;color:var(--text-light)">Không tìm thấy sách</p>';
        return;
    }

    container.innerHTML = books.map(book => {
        return `
            <div class="book-card">
                <img src="${book.coverImageURL || 'https://via.placeholder.com/250x300?text=Book'}" 
                     alt="${book.title}" class="book-image" onclick="viewBookDetail(${book.bookId})" style="cursor:pointer;">
                <div class="book-content">
                    <h3 class="book-title" onclick="viewBookDetail(${book.bookId})" style="cursor:pointer;">${book.title}</h3>
                    <p class="book-author">${book.author || 'N/A'}</p>
                    <span class="book-category">${book.category || 'N/A'}</span>
                    <div class="book-price">${formatMoney(book.price)}</div>
                    <div class="book-actions">
                        <button class="btn-add" onclick="addToCart(${book.bookId})">
                            Thêm vào giỏ
                        </button>
                    </div>
                </div>
            </div>
        `;
    }).join('');
}

function populatePackageSelect(packages) {
    const select = document.getElementById('giftPackageSelect');
    select.innerHTML = '<option value="">Không chọn gói quà</option>' +
        packages.map(pkg => `
            <option value="${pkg.giftPackageId}" data-fee="${pkg.packageFee}">
                ${pkg.packageName} - ${formatMoney(pkg.packageFee)}
            </option>
        `).join('');
}

// Search & Filter
function searchBooks() {
    const term = document.getElementById('searchBook').value.toLowerCase();
    const filtered = allBooks.filter(book =>
        book.title.toLowerCase().includes(term) ||
        book.author.toLowerCase().includes(term)
    );
    displayBooks(filtered);
}

function filterBooks(category, event) {
    document.querySelectorAll('.btn-filter').forEach(btn => btn.classList.remove('active'));
    event.target.classList.add('active');

    const filtered = category ? allBooks.filter(book => book.category === category) : allBooks;
    displayBooks(filtered);
}

// Cart Management
function addToCart(bookId) {
    const book = allBooks.find(b => b.bookId === bookId);
    if (!book) return;

    const existingItem = cart.find(item => item.bookId === bookId);

    if (existingItem) {
        // Nếu đã có trong giỏ, tăng số lượng
        existingItem.quantity += 1;
        showToast(`Đã tăng số lượng "${book.title}" (${existingItem.quantity})`, 'success');
    } else {
        // Nếu chưa có, thêm mới
        cart.push({
            bookId: book.bookId,
            title: book.title,
            author: book.author,
            price: book.price,
            quantity: 1
        });
        showToast(`Đã thêm "${book.title}" vào giỏ hàng`, 'success');
    }

    updateCart();
}

function updateCartQty(bookId, newQty) {
    if (newQty <= 0) {
        cart = cart.filter(item => item.bookId !== bookId);
    } else {
        const item = cart.find(item => item.bookId === bookId);
        if (item) item.quantity = newQty;
    }
    updateCart();
    displayCartItems();
}

function removeFromCart(bookId) {
    cart = cart.filter(item => item.bookId !== bookId);
    updateCart();
    displayCartItems();
}

function updateCart() {
    const total = cart.reduce((sum, item) => sum + item.quantity, 0);
    document.getElementById('cartBadge').textContent = total;
    updateSummary();
}

function displayCartItems() {
    const container = document.getElementById('cartItems');
    if (!cart.length) {
        container.innerHTML = '<p style="text-align:center;color:var(--text-light)">Giỏ hàng trống</p>';
        return;
    }

    container.innerHTML = cart.map(item => `
        <div class="cart-item">
            <div class="cart-item-info">
                <div class="cart-item-title">${item.title}</div>
                <div class="cart-item-author">${item.author || ''}</div>
                <div class="cart-item-price">${formatMoney(item.price)}</div>
            </div>
            <div class="cart-item-controls">
                <div class="qty-control">
                    <button class="qty-btn" onclick="updateCartQty(${item.bookId}, ${item.quantity - 1})">-</button>
                    <span class="qty-display">${item.quantity}</span>
                    <button class="qty-btn" onclick="updateCartQty(${item.bookId}, ${item.quantity + 1})">+</button>
                </div>
                <button class="cart-item-remove" onclick="removeFromCart(${item.bookId})">🗑️</button>
            </div>
        </div>
    `).join('');
}

function updateSummary() {
    const subtotal = cart.reduce((sum, item) => sum + (item.price * item.quantity), 0);

    const select = document.getElementById('giftPackageSelect');
    const giftFee = select.selectedOptions[0]?.dataset.fee || 0;

    const deliveryMethod = document.querySelector('[name="deliveryMethod"]')?.value || 'STANDARD';
    const shippingFee = deliveryMethod === 'EXPRESS' ? 50000 : 30000;

    const total = subtotal + Number(giftFee) + shippingFee;

    document.getElementById('subtotal').textContent = formatMoney(subtotal);
    document.getElementById('giftFee').textContent = formatMoney(giftFee);
    document.getElementById('shippingFee').textContent = formatMoney(shippingFee);
    document.getElementById('total').textContent = formatMoney(total);
}

// Checkout
function openCheckout() {
    if (!cart.length) {
        showToast('Giỏ hàng trống', 'warning');
        return;
    }
    displayCartItems();
    updateSummary();
    document.getElementById('checkoutModal').classList.add('show');
}

function closeCheckout() {
    document.getElementById('checkoutModal').classList.remove('show');
}

async function handleCheckout(e) {
    e.preventDefault();

    const form = e.target;

    // Tạo delivery date với giờ hiện tại
    const selectedDate = new Date(form.deliveryDate.value);
    const now = new Date();
    selectedDate.setHours(now.getHours(), now.getMinutes(), now.getSeconds());
    const deliveryDateTime = selectedDate.toISOString().slice(0, 19);

    const data = {
        userId: 1,
        recipientName: form.recipientName.value,
        recipientPhone: form.recipientPhone.value,
        recipientAddress: form.recipientAddress.value,
        message: form.message.value || null,
        giftPackageId: form.giftPackageId.value ? parseInt(form.giftPackageId.value) : null,
        deliveryDate: deliveryDateTime,
        deliveryMethod: form.deliveryMethod.value,
        items: cart.map(item => ({
            bookId: item.bookId,
            quantity: item.quantity
        }))
    };

    showLoading();
    try {
        await api('/order-gifts', {
            method: 'POST',
            body: JSON.stringify(data)
        });

        showToast('Đặt hàng thành công! Chuyển đến trang đơn hàng...', 'success');
        closeCheckout();
        cart = [];
        updateCart();
        displayBooks(allBooks);

        // Chuyển đến trang đơn hàng
        setTimeout(() => {
            window.location.href = 'orders.html';
        }, 1000);
    } finally {
        hideLoading();
    }
}

// Payment functions removed - now handled in orders.html

// Utilities
function formatMoney(amount) {
    return new Intl.NumberFormat('vi-VN').format(amount || 0) + '₫';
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

// Display Packages
function displayPackages(packages) {
    const container = document.getElementById('packagesContainer');
    if (!packages.length) {
        container.innerHTML = '<p style="text-align:center;color:var(--text-light)">Không có gói quà</p>';
        return;
    }

    container.innerHTML = packages.map(pkg => {
        const isSelected = selectedPackage && selectedPackage.giftPackageId === pkg.giftPackageId;
        return `
            <div class="package-card ${isSelected ? 'selected' : ''}" id="package-${pkg.giftPackageId}">
                <img src="${pkg.imageURL || 'https://via.placeholder.com/300x200?text=Gift'}" 
                     alt="${pkg.packageName}" class="package-image" onclick="viewPackageDetail(${pkg.giftPackageId})">
                <div class="package-content">
                    <h3 class="package-name" onclick="viewPackageDetail(${pkg.giftPackageId})">${pkg.packageName}</h3>
                    <p class="package-desc">${pkg.description || ''}</p>
                    <div class="package-items">
                        <span>📦 ${pkg.giftBox}</span>
                        <span>💌 ${pkg.greetingCard}</span>
                    </div>
                    <div class="package-price">${formatMoney(pkg.packageFee)}</div>
                    <button class="btn-select-package ${isSelected ? 'selected' : ''}" 
                            onclick="event.stopPropagation(); selectPackage(${pkg.giftPackageId})">
                        ${isSelected ? '✓ Đã chọn' : 'Chọn gói này'}
                    </button>
                </div>
            </div>
        `;
    }).join('');
}

function selectPackage(packageId) {
    const pkg = allPackages.find(p => p.giftPackageId === packageId);
    if (!pkg) return;

    if (selectedPackage && selectedPackage.giftPackageId === packageId) {
        // Bỏ chọn nếu đang chọn
        selectedPackage = null;
        showToast('Đã bỏ chọn gói quà', 'success');
    } else {
        selectedPackage = pkg;
        showToast(`Đã chọn gói "${pkg.packageName}"`, 'success');
    }

    displayPackages(allPackages);
    updateSummary();
}

// Book Detail Modal
function viewBookDetail(bookId) {
    const book = allBooks.find(b => b.bookId === bookId);
    if (!book) return;

    const modal = document.getElementById('bookDetailModal');
    const content = document.getElementById('bookDetailContent');

    content.innerHTML = `
        <div class="detail-view">
            <div class="detail-image-section">
                <img src="${book.coverImageURL || 'https://via.placeholder.com/300x400?text=Book'}" 
                     alt="${book.title}" class="detail-main-image">
            </div>
            <div class="detail-info-section">
                <h2 class="detail-title">${book.title}</h2>
                <p class="detail-author">Tác giả: ${book.author || 'N/A'}</p>
                <span class="detail-category">${book.category || 'N/A'}</span>
                ${book.rating ? `<div class="detail-rating">⭐ ${book.rating}/5.0</div>` : ''}
                <div class="detail-price">${formatMoney(book.price)}</div>
                <div class="detail-stock">Còn lại: ${book.stock || 0} cuốn</div>
                ${book.description ? `
                    <div class="detail-description">
                        <h4>Mô tả:</h4>
                        <p>${book.description}</p>
                    </div>
                ` : ''}
                <button class="btn btn-primary btn-block" onclick="addToCart(${book.bookId}); closeBookDetail();">
                    Thêm vào giỏ hàng
                </button>
            </div>
        </div>
    `;

    modal.classList.add('show');
}

function closeBookDetail() {
    document.getElementById('bookDetailModal').classList.remove('show');
}

// Package Detail Modal
function viewPackageDetail(packageId) {
    const pkg = allPackages.find(p => p.giftPackageId === packageId);
    if (!pkg) return;

    const modal = document.getElementById('packageDetailModal');
    const content = document.getElementById('packageDetailContent');

    content.innerHTML = `
        <div class="detail-view">
            <div class="detail-image-section">
                <img src="${pkg.imageURL || 'https://via.placeholder.com/400x300?text=Gift'}" 
                     alt="${pkg.packageName}" class="detail-main-image">
            </div>
            <div class="detail-info-section">
                <h2 class="detail-title">${pkg.packageName}</h2>
                <div class="detail-price">${formatMoney(pkg.packageFee)}</div>
                ${pkg.description ? `
                    <div class="detail-description">
                        <p>${pkg.description}</p>
                    </div>
                ` : ''}
                <div class="package-details-list">
                    <h4>Bao gồm:</h4>
                    <div class="package-detail-item">
                        <span class="package-detail-icon">📦</span>
                        <div>
                            <strong>Hộp quà:</strong>
                            <p>${pkg.giftBox}</p>
                        </div>
                    </div>
                    <div class="package-detail-item">
                        <span class="package-detail-icon">💌</span>
                        <div>
                            <strong>Thiệp chúc mừng:</strong>
                            <p>${pkg.greetingCard}</p>
                        </div>
                    </div>
                    <div class="package-detail-item">
                        <span class="package-detail-icon">📄</span>
                        <div>
                            <strong>Giấy gói:</strong>
                            <p>${pkg.paperType}</p>
                        </div>
                    </div>
                </div>
                <button class="btn btn-primary btn-block" onclick="closePackageDetail();">
                    Đóng
                </button>
            </div>
        </div>
    `;

    modal.classList.add('show');
}

function closePackageDetail() {
    document.getElementById('packageDetailModal').classList.remove('show');
}

// Display Packages with Selection
function displayPackages(packages) {
    const container = document.getElementById('packagesContainer');
    if (!packages.length) {
        container.innerHTML = '<p style="text-align:center;color:var(--text-light)">Không có gói quà</p>';
        return;
    }

    container.innerHTML = packages.map(pkg => {
        const isSelected = selectedPackage && selectedPackage.giftPackageId === pkg.giftPackageId;
        return `
            <div class="package-card ${isSelected ? 'selected' : ''}" id="package-${pkg.giftPackageId}">
                <img src="${pkg.imageURL || 'https://via.placeholder.com/300x200?text=Gift'}" 
                     alt="${pkg.packageName}" class="package-image" onclick="viewPackageDetail(${pkg.giftPackageId})">
                <div class="package-content">
                    <h3 class="package-name" onclick="viewPackageDetail(${pkg.giftPackageId})">${pkg.packageName}</h3>
                    <p class="package-desc">${pkg.description || ''}</p>
                    <div class="package-items">
                        <span>📦 ${pkg.giftBox}</span>
                        <span>💌 ${pkg.greetingCard}</span>
                    </div>
                    <div class="package-price">${formatMoney(pkg.packageFee)}</div>
                    <button class="btn-select-package ${isSelected ? 'selected' : ''}" 
                            onclick="event.stopPropagation(); selectPackage(${pkg.giftPackageId})">
                        ${isSelected ? '✓ Đã chọn' : 'Chọn gói này'}
                    </button>
                </div>
            </div>
        `;
    }).join('');
}

// Select Package from UI
function selectPackage(packageId) {
    const pkg = allPackages.find(p => p.giftPackageId === packageId);
    if (!pkg) return;

    if (selectedPackage && selectedPackage.giftPackageId === packageId) {
        // Bỏ chọn
        selectedPackage = null;
        showToast('Đã bỏ chọn gói quà', 'success');
        const select = document.getElementById('giftPackageSelect');
        if (select) select.value = '';
    } else {
        // Chọn gói mới
        selectedPackage = pkg;
        showToast(`Đã chọn gói "${pkg.packageName}"`, 'success');
        const select = document.getElementById('giftPackageSelect');
        if (select) select.value = packageId;
    }

    displayPackages(allPackages);
}

// Update when dropdown changes
function onPackageSelectChange() {
    const select = document.getElementById('giftPackageSelect');
    const packageId = parseInt(select.value);

    if (packageId) {
        selectedPackage = allPackages.find(p => p.giftPackageId === packageId);
    } else {
        selectedPackage = null;
    }

    displayPackages(allPackages);
}
