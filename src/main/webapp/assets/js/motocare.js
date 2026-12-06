const menu = document.querySelector('[data-menu-toggle]');
const sidebar = document.getElementById('sidebar');

if (menu && sidebar) {
    document.body.classList.add('menu-ready');
    menu.hidden = false;

    function setMenu(open) {
        sidebar.classList.toggle('is-open', open);
        menu.setAttribute('aria-expanded', String(open));
        menu.setAttribute('aria-label', open ? 'Tutup navigasi' : 'Buka navigasi');
    }

    menu.addEventListener('click', () => {
        const open = menu.getAttribute('aria-expanded') === 'true';
        setMenu(!open);
        if (!open) sidebar.querySelector('nav a').focus();
    });
    document.addEventListener('keydown', event => {
        if (event.key === 'Escape' && menu.getAttribute('aria-expanded') === 'true') {
            setMenu(false);
            menu.focus();
        }
    });
}

const vehicleForm = document.querySelector('[data-vehicle-form]');
if (vehicleForm) {
    const vehicleType = vehicleForm.elements.jenis;
    const specifications = vehicleForm.querySelectorAll('[data-specification]');

    function updateSpecification() {
        for (const field of specifications) {
            const active = field.dataset.specification === vehicleType.value;
            const input = field.querySelector('input');
            field.hidden = !active;
            input.disabled = !active;
            input.required = active;
        }
    }

    vehicleType.addEventListener('change', updateSpecification);
    window.addEventListener('pageshow', updateSpecification);
    updateSpecification();
}

const discountForm = document.querySelector('[data-discount-form]');
if (discountForm) {
    const policy = discountForm.elements.diskon;
    const percentField = discountForm.querySelector('[data-discount-percent]');
    const percentage = discountForm.elements.persen;

    function updateDiscount() {
        const selected = policy.value === 'percent';
        percentField.hidden = !selected;
        percentage.disabled = !selected;
        percentage.required = selected;
    }

    policy.addEventListener('change', updateDiscount);
    window.addEventListener('pageshow', updateDiscount);
    updateDiscount();
}

const printInvoice = document.querySelector('[data-print-invoice]');
if (printInvoice) {
    printInvoice.hidden = false;
    printInvoice.addEventListener('click', () => window.print());
}
