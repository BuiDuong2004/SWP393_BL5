// Tương tác phòng và giường dùng chung cho Admin và Manager.
document.addEventListener('DOMContentLoaded', function () {
    const workspace = document.querySelector('.facility-workspace');
    if (!workspace) return;

    // 1. Hàm tiện ích lấy phần tử form theo name và gán giá trị an toàn
    const field = (form, name) => form.elements.namedItem(name);
    const set = (form, name, value) => {
        const input = field(form, name);
        if (input && 'value' in input) input.value = value == null ? '' : value;
    };

    // 2. Lọc danh sách giường trống theo phòng đang chọn (dùng dữ liệu server dựng sẵn trong #availableBedOptions)
    const bedOptions = Array.from(document.querySelector('#availableBedOptions')?.content.querySelectorAll('option') || []);
    function refreshBeds(roomSelect, selectedBed) {
        const select = document.getElementById(roomSelect.dataset.bedSelect);
        if (!select) return;
        const options = bedOptions.filter(option => option.dataset.roomId === roomSelect.value);
        const placeholder = new Option(!roomSelect.value ? 'Chọn phòng trước' : (options.length ? 'Chọn giường trống' : 'Phòng không còn giường trống'), '');
        select.replaceChildren(placeholder, ...options.map(option => option.cloneNode(true)));
        select.disabled = !roomSelect.value || options.length === 0;
        if (selectedBed) select.value = selectedBed;
    }
    document.querySelectorAll('[data-bed-select]').forEach(select => {
        select.addEventListener('change', () => refreshBeds(select));
        refreshBeds(select);
    });

    // 3. Khóa chọn trạng thái nếu giường đang OCCUPIED và bật input ẩn #occupiedBedStatus để vẫn gửi đúng giá trị khi submit
    function updateBedStatus(form, status) {
        const occupied = status === 'OCCUPIED';
        document.getElementById('bedStatus').disabled = occupied;
        document.getElementById('bedStatus').value = status || 'AVAILABLE';
        document.getElementById('occupiedBedStatus').disabled = !occupied;
        document.getElementById('bedRuleHint').textContent = occupied
            ? 'Giường đang có bệnh nhân. Chuyển hoặc giải phóng giường trước khi thay đổi trạng thái.'
            : 'Số giường mới không được vượt sức chứa phòng.';
    }

    // Hiển thị thông tin bệnh nhân + giường hiện tại trong modal Chuyển giường / Giải phóng
    function assignmentContext(modal, label) {
        const context = modal.querySelector('[data-assignment-context]');
        if (context) context.textContent = label || '';
        set(modal.querySelector('form'), 'contextLabel', label);
    }

    // 4. Đổ dữ liệu từ thuộc tính data-* của nút vừa bấm vào đúng modal khi chuẩn bị mở
    document.querySelectorAll('.facility-modal-form').forEach(form => {
        const modal = form.closest('.modal');
        modal.addEventListener('show.bs.modal', event => {
            // Bỏ qua khi modal được mở lại bằng code sau lỗi POST để giữ nguyên dữ liệu người dùng vừa nhập.
            if (!event.relatedTarget) return;
            const data = event.relatedTarget.dataset;
            form.reset();
            form.querySelectorAll('input, textarea').forEach(input => input.setCustomValidity(''));
            const error = modal.querySelector('[data-modal-error]');
            if (error) error.hidden = true;
            if (modal.id === 'roomModal') {
                // Modal Thêm / Sửa phòng: tự nâng min sức chứa và khóa đổi loại/trạng thái nếu phòng đang có giường hoặc bệnh nhân
                document.getElementById('roomModalTitle').textContent = data.roomId ? 'Chỉnh sửa phòng' : 'Thêm phòng';
                for (const [name, value] of Object.entries({id: data.roomId || 0, roomCode: data.roomCode,
                    name: data.roomName, roomType: data.roomType || 'PATIENT_ROOM', floorNo: data.floorNo,
                    capacity: data.capacity || 1, status: data.status || 'ACTIVE'})) set(form, name, value);
                const bedCount = Number(data.bedCount || 0);
                const occupied = Number(data.occupiedCount || 0) > 0;
                field(form, 'capacity').min = Math.max(1, bedCount);
                Array.from(field(form, 'roomType').options).forEach(option => { option.disabled = bedCount > 0 && option.value !== 'PATIENT_ROOM'; });
                Array.from(field(form, 'status').options).forEach(option => { option.disabled = occupied && option.value !== 'ACTIVE'; });
                document.getElementById('roomRuleHint').textContent = occupied
                    ? 'Phòng đang có bệnh nhân nên phải giữ trạng thái hoạt động.'
                    : (bedCount > 0 ? 'Sức chứa không được nhỏ hơn ' + bedCount + ' giường hiện có.' : 'Chỉ phòng bệnh mới có thể thêm giường nội trú.');
            } else if (modal.id === 'bedModal') {
                // Modal Thêm / Sửa giường
                document.getElementById('bedModalTitle').textContent = data.bedId ? 'Chỉnh sửa giường' : 'Thêm giường';
                set(form, 'id', data.bedId || 0);
                set(form, 'bedNumber', data.bedNumber);
                updateBedStatus(form, data.status || 'AVAILABLE');
            } else if (modal.id === 'assignModal') {
                // Modal Bố trí bệnh nhân: chọn sẵn phòng & giường nếu bấm trực tiếp từ thẻ giường trống
                set(form, 'assignRoomId', data.roomId || '');
                refreshBeds(document.getElementById('assignRoom'), data.bedId);
            } else if (modal.id === 'transferModal' || modal.id === 'releaseModal') {
                // Modal Chuyển giường / Giải phóng: gắn assignmentId và nhãn ngữ cảnh bệnh nhân - giường
                set(form, 'assignmentId', data.assignmentId);
                assignmentContext(modal, data.contextLabel);
                if (modal.id === 'transferModal') refreshBeds(document.getElementById('transferRoom'));
            }
        });
        // Tự động focus vào ô nhập đầu tiên khi modal hiển thị xong
        modal.addEventListener('shown.bs.modal', () => {
            modal.querySelector('input:not([type="hidden"]):not([disabled]), select:not([disabled]), textarea')?.focus();
        });
        form.addEventListener('submit', event => {
            // Kiểm tra dữ liệu chung có thể đã hủy gửi form ở pha capture.
            if (event.defaultPrevented) return;
            const button = form.querySelector('[type="submit"]');
            if (button) { button.disabled = true; button.textContent = 'Đang lưu…'; }
        });
    });

    // 5. Tìm kiếm theo mã/tên (không phân biệt dấu tiếng Việt) và lọc trạng thái phòng ngay trên trình duyệt
    const search = document.getElementById('roomSearch');
    const roomStatus = document.getElementById('roomStatusFilter');
    const normalize = text => text.normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/đ/g, 'd').replace(/Đ/g, 'D').toLocaleLowerCase('vi');
    function filterRooms() {
        let visible = 0;
        document.querySelectorAll('[data-room-search]').forEach(card => {
            card.hidden = !normalize(card.dataset.roomSearch).includes(normalize(search.value.trim()))
                || (!!roomStatus.value && card.dataset.roomStatus !== roomStatus.value);
            if (!card.hidden) visible++;
        });
        document.getElementById('noRooms').hidden = visible > 0;
    }
    search?.addEventListener('input', filterRooms);
    roomStatus?.addEventListener('change', filterRooms);

    // 6. Nếu lần POST trước bị lỗi (PRG redirect về kèm data-reopen-modal), khôi phục dữ liệu từ #facilityFormState và mở lại đúng modal
    const reopen = document.getElementById(workspace.dataset.reopenModal);
    if (reopen && window.bootstrap) {
        const form = reopen.querySelector('form');
        const saved = {};
        document.querySelectorAll('#facilityFormState [data-field-name]').forEach(input => { saved[input.dataset.fieldName] = input.value; });
        for (const [name, value] of Object.entries(saved)) {
            if (name !== 'status') set(form, name, value);
        }
        if (reopen.id === 'bedModal') {
            updateBedStatus(form, saved.status);
            document.getElementById('bedModalTitle').textContent = Number(saved.id) ? 'Chỉnh sửa giường' : 'Thêm giường';
        } else if (reopen.id === 'roomModal') {
            set(form, 'status', saved.status);
            document.getElementById('roomModalTitle').textContent = Number(saved.id) ? 'Chỉnh sửa phòng' : 'Thêm phòng';
        }
        if (reopen.id === 'assignModal') refreshBeds(document.getElementById('assignRoom'), saved.bedId);
        if (reopen.id === 'transferModal') refreshBeds(document.getElementById('transferRoom'), saved.targetBedId);
        if (saved.contextLabel) assignmentContext(reopen, saved.contextLabel);
        reopen.querySelector('[data-modal-error]').hidden = false;
        bootstrap.Modal.getOrCreateInstance(reopen).show();
    }
});
