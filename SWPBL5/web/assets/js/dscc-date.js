(function () {
    function isoToDisplay(iso) {
        if (!iso || !/^\d{4}-\d{2}-\d{2}$/.test(iso)) {
            return '';
        }
        const parts = iso.split('-');
        return parts[2] + '/' + parts[1] + '/' + parts[0];
    }

    function parseDisplayToIso(val) {
        const m = /^(\d{2})\/(\d{2})\/(\d{4})$/.exec((val || '').trim());
        if (!m) {
            return null;
        }
        const day = parseInt(m[1], 10);
        const month = parseInt(m[2], 10);
        const year = parseInt(m[3], 10);
        if (month < 1 || month > 12 || day < 1 || day > 31) {
            return null;
        }
        const check = new Date(year, month - 1, day);
        if (check.getFullYear() !== year || check.getMonth() !== month - 1 || check.getDate() !== day) {
            return null;
        }
        return m[3] + '-' + m[2] + '-' + m[1];
    }

    function formatDigitsForward(raw) {
        const digits = raw.replace(/\D/g, '').slice(0, 8);
        if (digits.length < 2) {
            return digits;
        }
        if (digits.length === 2) {
            return digits + '/';
        }
        if (digits.length < 4) {
            return digits.slice(0, 2) + '/' + digits.slice(2);
        }
        if (digits.length === 4) {
            return digits.slice(0, 2) + '/' + digits.slice(2) + '/';
        }
        return digits.slice(0, 2) + '/' + digits.slice(2, 4) + '/' + digits.slice(4);
    }

    function initDateField(textEl) {
        const hiddenEl = document.getElementById(textEl.dataset.hiddenId);
        const pickerEl = document.getElementById(textEl.dataset.pickerId);
        const errorEl = document.getElementById(textEl.dataset.errorId);
        const btnEl = textEl.parentElement.querySelector('.dscc-date-btn');
        if (!hiddenEl || !errorEl) {
            return null;
        }

        const minIso = textEl.dataset.min || '';
        const maxIso = textEl.dataset.max || '';
        const minMsg = textEl.dataset.minMsg || ('Ngày không được nhỏ hơn ' + isoToDisplay(minIso) + '.');
        const maxMsg = textEl.dataset.maxMsg || ('Ngày không được lớn hơn ' + isoToDisplay(maxIso) + '.');

        if (hiddenEl.value) {
            const disp = isoToDisplay(hiddenEl.value);
            if (disp) {
                textEl.value = disp;
                if (pickerEl) {
                    pickerEl.value = hiddenEl.value;
                }
            }
        }

        function setState(msg) {
            textEl.setCustomValidity(msg || '');
            if (msg) {
                errorEl.textContent = msg;
                textEl.classList.add('is-invalid');
                return false;
            }
            textEl.classList.remove('is-invalid');
            return true;
        }

        function isFieldActive() {
            return !textEl.disabled && textEl.offsetParent !== null;
        }

        function validate(strictIncomplete) {
            if (!isFieldActive()) {
                return setState('');
            }
            const raw = textEl.value.trim();
            const isReq = textEl.dataset.required === 'true';

            if (!raw) {
                hiddenEl.value = '';
                if (pickerEl) {
                    pickerEl.value = '';
                }
                return isReq && strictIncomplete ? setState('Vui lòng nhập ngày (dd/mm/yyyy).') : setState('');
            }

            if (raw.length < 10) {
                hiddenEl.value = '';
                return strictIncomplete
                        ? setState('Vui lòng nhập đầy đủ theo định dạng dd/mm/yyyy (năm 4 chữ số).')
                        : setState('');
            }

            const iso = parseDisplayToIso(raw);
            if (!iso) {
                hiddenEl.value = '';
                return setState('Ngày không tồn tại hoặc sai định dạng dd/mm/yyyy.');
            }
            if (minIso && iso < minIso) {
                hiddenEl.value = '';
                return setState(minMsg);
            }
            if (maxIso && iso > maxIso) {
                hiddenEl.value = '';
                return setState(maxMsg);
            }
            const afterId = textEl.dataset.afterId;
            if (afterId) {
                const afterEl = document.getElementById(afterId);
                if (afterEl && afterEl.value && iso < afterEl.value) {
                    hiddenEl.value = '';
                    return setState(textEl.dataset.afterMsg || 'Ngày kết thúc phải bằng hoặc sau ngày bắt đầu.');
                }
            }

            hiddenEl.value = iso;
            if (pickerEl) {
                pickerEl.value = iso;
            }
            return setState('');
        }

        textEl.addEventListener('input', function (e) {
            const isDelete = e.inputType && e.inputType.startsWith('delete');
            if (isDelete) {
                textEl.value = textEl.value.replace(/[^\d/]/g, '').slice(0, 10);
            } else {
                textEl.value = formatDigitsForward(textEl.value);
            }
            validate(false);
        });

        textEl.addEventListener('blur', function () {
            validate(true);
        });

        if (pickerEl) {
            pickerEl.addEventListener('change', function () {
                if (pickerEl.value) {
                    textEl.value = isoToDisplay(pickerEl.value);
                    validate(true);
                }
            });
            if (btnEl) {
                btnEl.addEventListener('click', function () {
                    if (typeof pickerEl.showPicker === 'function') {
                        try {
                            pickerEl.showPicker();
                            return;
                        } catch (err) {
                            // Fallback below
                        }
                    }
                    pickerEl.focus();
                    pickerEl.click();
                });
            }
        }

        return {
            el: textEl,
            validateStrict: function () {
                return validate(true);
            },
            resetValidation: function () {
                return setState('');
            }
        };
    }

    function validatePdfInput(fileEl) {
        if (!fileEl) {
            return true;
        }
        const errEl = fileEl.dataset.errorId ? document.getElementById(fileEl.dataset.errorId) : null;
        if (!fileEl.files || fileEl.files.length === 0) {
            fileEl.setCustomValidity('');
            fileEl.classList.remove('is-invalid');
            return true;
        }
        const file = fileEl.files[0];
        let msg = '';
        if (!/\.pdf$/i.test(file.name)) {
            msg = 'Chỉ chấp nhận tệp định dạng PDF (.pdf).';
        } else if (file.size > 10 * 1024 * 1024) {
            msg = 'Dung lượng file bệnh án PDF phải nhỏ hơn 10MB.';
        }
        fileEl.setCustomValidity(msg);
        if (msg) {
            if (errEl) {
                errEl.textContent = msg;
            }
            fileEl.classList.add('is-invalid');
            return false;
        }
        fileEl.classList.remove('is-invalid');
        return true;
    }

    document.addEventListener('DOMContentLoaded', function () {
        const inputs = document.querySelectorAll('.dscc-date-text');
        const byForm = new Map();

        inputs.forEach(function (el) {
            const api = initDateField(el);
            if (!api || !el.form) {
                return;
            }
            if (!byForm.has(el.form)) {
                byForm.set(el.form, []);
            }
            byForm.get(el.form).push(api);
        });

        document.querySelectorAll('.dscc-pdf-input').forEach(function (fileEl) {
            fileEl.addEventListener('change', function () {
                validatePdfInput(fileEl);
            });
            if (fileEl.form && !byForm.has(fileEl.form)) {
                byForm.set(fileEl.form, []);
            }
        });

        document.querySelectorAll('.dscc-stay-select').forEach(function (sel) {
            function syncStayRequirement() {
                const targetId = sel.dataset.departureInputId;
                const reqMarkId = sel.dataset.departureReqMarkId;
                const target = targetId ? document.getElementById(targetId) : null;
                const mark = reqMarkId ? document.getElementById(reqMarkId) : null;
                if (!target) {
                    return;
                }
                const isShort = sel.value === 'SHORT_TERM';
                target.dataset.required = isShort ? 'true' : 'false';
                target.required = isShort;
                if (mark) {
                    mark.classList.toggle('d-none', !isShort);
                }
                if (!isShort) {
                    target.setCustomValidity('');
                    target.classList.remove('is-invalid');
                }
            }
            sel.addEventListener('change', syncStayRequirement);
            syncStayRequirement();
        });

        byForm.forEach(function (apis, form) {
            form.addEventListener('submit', function (e) {
                let firstBad = null;
                apis.forEach(function (api) {
                    if (!api.validateStrict() && !firstBad) {
                        firstBad = api.el;
                    }
                });
                form.querySelectorAll('.dscc-pdf-input').forEach(function (fileEl) {
                    if (!validatePdfInput(fileEl) && !firstBad) {
                        firstBad = fileEl;
                    }
                });
                if (firstBad) {
                    e.preventDefault();
                    firstBad.focus();
                    firstBad.reportValidity();
                }
            });
        });
    });
})();
