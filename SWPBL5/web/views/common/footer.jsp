<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java" %>

<!-- Bootstrap 5.3 JS Bundle -->
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script>
(function () {
    document.querySelectorAll('input[name="idCardNo"]').forEach(function (el) {
        function sanitizeCccd() {
            var digits = el.value.replace(/\D/g, '').slice(0, 12);
            if (el.value !== digits) {
                el.value = digits;
            }
            if (digits.length > 0 && digits.length !== 12) {
                el.setCustomValidity('Số CCCD phải gồm đúng 12 chữ số.');
            } else {
                el.setCustomValidity('');
            }
        }
        el.addEventListener('input', sanitizeCccd);
        el.addEventListener('blur', sanitizeCccd);
    });

    document.addEventListener('input', function (e) {
        var el = e.target;
        if (!el || el.classList.contains('dscc-date-text') || el.name === 'idCardNo') return;
        if ((el.tagName === 'INPUT' || el.tagName === 'TEXTAREA') && el.type !== 'file') {
            el.setCustomValidity('');
        }
    });

    document.addEventListener('submit', function (e) {
        var form = e.target;
        if (!form || form.tagName !== 'FORM') return;
        var fields = form.querySelectorAll('input, textarea');
        for (var i = 0; i < fields.length; i++) {
            var f = fields[i];
            if (f.disabled || f.offsetParent === null) continue;
            if (f.type === 'hidden' || f.type === 'file' || f.type === 'password' || f.type === 'checkbox' || f.type === 'radio') continue;
            if (f.classList.contains('dscc-date-text')) continue;

            if (f.name === 'idCardNo') {
                f.value = f.value.replace(/\D/g, '').slice(0, 12);
                if ((f.required && f.value.length !== 12) || (f.value.length > 0 && f.value.length !== 12)) {
                    f.setCustomValidity('Số CCCD phải gồm đúng 12 chữ số.');
                    e.preventDefault();
                    f.focus();
                    f.reportValidity();
                    return;
                }
                f.setCustomValidity('');
                continue;
            }

            if (f.required && f.value.trim().length === 0) {
                f.value = '';
                f.setCustomValidity('Vui lòng nhập nội dung hợp lệ (không chỉ chứa khoảng trắng).');
                e.preventDefault();
                f.focus();
                f.reportValidity();
                return;
            }
        }
    }, true);
})();
</script>
</body>
</html>
