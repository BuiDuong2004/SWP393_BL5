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

    function normalizeExamDisplayDate(raw) {
        if (!raw) return '';
        const s = raw.trim();
        const mIso = /^(\d{4})[-/](\d{1,2})[-/](\d{1,2})$/.exec(s);
        if (mIso) {
            return mIso[3].padStart(2, '0') + '/' + mIso[2].padStart(2, '0') + '/' + mIso[1];
        }
        const mDmy = /^(\d{1,2})[-/](\d{1,2})[-/](\d{4})$/.exec(s);
        if (mDmy) {
            return mDmy[1].padStart(2, '0') + '/' + mDmy[2].padStart(2, '0') + '/' + mDmy[3];
        }
        return s;
    }

    function mapExamGender(raw) {
        if (!raw) return '';
        const g = raw.trim().toLowerCase();
        if (g === 'm' || g === 'nam' || g === 'male') return 'M';
        if (g === 'f' || g === 'nữ' || g === 'nu' || g === 'female') return 'F';
        if (g === 'o' || g === 'khác' || g === 'khac' || g === 'other') return 'O';
        return '';
    }

    function buildExamSummary(f) {
        const parts = [];
        const history = [];
        if (f.ts_tang_huyet_ap === '1') history.push('Tăng huyết áp');
        if (f.ts_dai_thao_duong === '1') history.push('Đái tháo đường');
        if (f.ts_tim_mach === '1') history.push('Bệnh tim mạch');
        if (f.ts_than_kinh === '1') history.push('Bệnh thần kinh / sa sút trí tuệ');
        if (history.length) parts.push('Tiền sử bệnh: ' + history.join(', '));
        if (f.thuoc_dang_dung && f.thuoc_dang_dung.trim()) {
            parts.push('Thuốc đang dùng: ' + f.thuoc_dang_dung.trim());
        }
        const vitals = [];
        if (f.huyet_ap && f.huyet_ap.trim()) vitals.push('HA ' + f.huyet_ap.trim());
        if (f.mach && f.mach.trim()) vitals.push('Mạch ' + f.mach.trim());
        if (f.chieu_cao && f.chieu_cao.trim()) vitals.push('Cao ' + f.chieu_cao.trim() + ' cm');
        if (f.can_nang && f.can_nang.trim()) vitals.push('Nặng ' + f.can_nang.trim() + ' kg');
        if (f.phan_loai_the_luc && f.phan_loai_the_luc.trim()) vitals.push('Thể lực: ' + f.phan_loai_the_luc.trim());
        if (vitals.length) parts.push('Chỉ số thể lực: ' + vitals.join(' | '));
        if (f.than_kinh && f.than_kinh.trim()) {
            parts.push('Thần kinh - tâm thần: ' + f.than_kinh.trim());
        }
        if (f.phan_loai_suc_khoe && f.phan_loai_suc_khoe.trim()) {
            parts.push('Phân loại sức khỏe: ' + f.phan_loai_suc_khoe.trim());
        }
        if (f.ket_luan && f.ket_luan.trim()) {
            parts.push('Kết luận khám: ' + f.ket_luan.trim());
        }
        return parts.join('\n');
    }

    function applyExamFieldsToForm(form, f) {
        if (!form || !f) return;
        function setByName(name, val) {
            if (!val || !String(val).trim()) return;
            const el = form.querySelector('[name="' + name + '"]');
            if (el) {
                el.value = String(val).trim();
                el.setCustomValidity('');
            }
        }
        setByName('patientName', f.ho_ten);

        const dobDisplay = form.querySelector('.dscc-date-text[data-hidden-id*="Dob"]');
        const dobNorm = normalizeExamDisplayDate(f.ngay_sinh);
        if (dobDisplay && dobNorm) {
            dobDisplay.value = dobNorm;
            dobDisplay.dispatchEvent(new Event('blur'));
        }

        const genderCode = mapExamGender(f.gioi_tinh);
        if (genderCode) {
            setByName('patientGender', genderCode);
        }
        if (f.cccd) {
            const digits = f.cccd.replace(/\D/g, '').slice(0, 12);
            if (digits) {
                setByName('idCardNo', digits);
                const cccdEl = form.querySelector('input[name="idCardNo"]');
                if (cccdEl) cccdEl.dispatchEvent(new Event('input'));
            }
        }
        setByName('address', f.dia_chi);
        if (f.ho_ten && f.ho_ten.trim()) {
            setByName('title', 'Đăng ký tiếp nhận ' + f.ho_ten.trim());
        }
        const summary = buildExamSummary(f);
        if (summary) {
            setByName('content', summary);
        }
    }

    function initDocxAutoFill(input) {
        const checkUrl = input.dataset.checkUrl;
        if (!checkUrl || !input.parentElement) return;
        const err = input.parentElement.querySelector('.dscc-docx-error');
        const okBanner = input.parentElement.querySelector('.dscc-docx-ok');
        let checking = false;

        function fail(msg) {
            if (okBanner) okBanner.classList.add('d-none');
            if (err) {
                err.textContent = msg;
                err.style.display = 'block';
                err.style.color = '#dc3545';
            }
            input.value = '';
        }

        input.addEventListener('change', function () {
            if (err) {
                err.textContent = '';
                err.style.display = '';
            }
            if (okBanner) okBanner.classList.add('d-none');
            if (!input.files || !input.files.length) return;
            const fd = new FormData();
            fd.append('medicalFile', input.files[0]);
            const csrfInput = input.form ? input.form.querySelector('input[name="csrfToken"]') : null;
            const csrfToken = csrfInput ? csrfInput.value : '';
            if (csrfToken) fd.append('csrfToken', csrfToken);
            const headers = csrfToken ? {'X-CSRF-Token': csrfToken} : {};
            checking = true;
            fetch(checkUrl, {method: 'POST', body: fd, headers: headers, credentials: 'same-origin'})
                .then(function (r) {
                    if (!r.ok) throw new Error('http ' + r.status);
                    return r.json();
                })
                .then(function (j) {
                    if (!j.ok) {
                        fail(j.message || 'Không đọc được file');
                    } else {
                        applyExamFieldsToForm(input.form, j.fields);
                        if (okBanner) okBanner.classList.remove('d-none');
                    }
                })
                .catch(function () { fail('Không kiểm tra được file lúc này, vui lòng thử lại.'); })
                .finally(function () { checking = false; });
        });

        if (input.form) {
            input.form.addEventListener('submit', function (e) {
                if (checking) {
                    e.preventDefault();
                    if (err) {
                        err.textContent = 'Đang kiểm tra file, vui lòng đợi...';
                        err.style.display = 'block';
                    }
                }
            });
        }
    }

    document.addEventListener('DOMContentLoaded', function () {
        document.querySelectorAll('.dscc-docx-autofill').forEach(initDocxAutoFill);
        document.querySelectorAll('.dscc-care-type-select').forEach(function (typeEl) {
            const targetId = typeEl.dataset.patientSelectId;
            const patientEl = targetId ? document.getElementById(targetId) : null;
            if (!patientEl) return;
            function syncCarePatientReq() {
                patientEl.required = typeEl.value !== 'QUESTION';
            }
            typeEl.addEventListener('change', syncCarePatientReq);
            syncCarePatientReq();
        });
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

        document.querySelectorAll('.dscc-stay-select').forEach(function (sel) {
            function syncStayRequirement() {
                const targetId = sel.dataset.departureInputId;
                const reqMarkId = sel.dataset.departureReqMarkId;
                const target = targetId ? document.getElementById(targetId) : null;
                const mark = reqMarkId ? document.getElementById(reqMarkId) : null;
                if (!target) {
                    return;
                }
                if (!target.dataset.origPlaceholder) {
                    target.dataset.origPlaceholder = target.placeholder || 'dd/mm/yyyy';
                }
                const hiddenEl = target.dataset.hiddenId ? document.getElementById(target.dataset.hiddenId) : null;
                const pickerEl = target.dataset.pickerId ? document.getElementById(target.dataset.pickerId) : null;
                const btnEl = target.parentElement ? target.parentElement.querySelector('.dscc-date-btn') : null;
                const isShort = sel.value === 'SHORT_TERM';
                target.dataset.required = isShort ? 'true' : 'false';
                target.required = isShort;
                target.disabled = !isShort;
                if (btnEl) {
                    btnEl.disabled = !isShort;
                }
                if (mark) {
                    mark.classList.toggle('d-none', !isShort);
                }
                if (!isShort) {
                    target.value = '';
                    target.placeholder = 'Không cần (ở lâu dài)';
                    if (hiddenEl) hiddenEl.value = '';
                    if (pickerEl) pickerEl.value = '';
                    target.setCustomValidity('');
                    target.classList.remove('is-invalid');
                } else {
                    target.placeholder = target.dataset.origPlaceholder;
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
                if (firstBad) {
                    e.preventDefault();
                    firstBad.focus();
                    firstBad.reportValidity();
                }
            });
        });
    });
})();
