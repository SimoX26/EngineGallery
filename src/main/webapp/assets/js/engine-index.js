(function () {
    'use strict';

    const page = document.querySelector('[data-index-url]');
    if (!page) return;

    const base = page.dataset.indexUrl;
    const get = (id) => document.getElementById(id);
    const form = get('engineIndexForm');
    const fields = form.elements;
    const rows = get('engineIndexRows');
    const saveButton = get('engineIndexSave');
    const cancelButton = get('engineIndexCancel');
    const status = get('engineIndexStatus');
    const pageError = get('engineIndexError');
    const formError = get('engineIndexFormError');
    const csrf = fields.csrfToken.value;
    const diameterFormat = new Intl.NumberFormat('it-IT', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2,
        useGrouping: false
    });
    let mutationInProgress = false;
    let entries = [];
    let sortKey = 'cylinderDiameterMm';
    let sortDirection = 1;
    const sortButtons = page.querySelectorAll('.engine-index-sort');
    const textCollator = new Intl.Collator('it', {sensitivity: 'base', numeric: true});

    const emptyState = get('engineIndexEmpty');
    const liveSearch = window.EngineGalleryLiveSearch.init({
        input: get('engineIndexSearch'),
        groups: [{selector: '#engineIndexRows tr'}],
        emptyState,
        showEmptyWhenBlank: true,
        onAfterFilter({keyword}) {
            emptyState.textContent = keyword ? 'Nessun motore corrisponde alla ricerca.' : 'L’indice motori è vuoto.';
        }
    });

    function show(element, message = '') {
        element.textContent = message;
        element.hidden = !message;
    }

    async function request(path, options) {
        const response = await fetch(base + path, options);
        if (response.redirected) {
            throw new Error('La sessione è scaduta. Ricarica la pagina per accedere di nuovo.');
        }
        if (!response.ok) {
            const type = response.headers.get('Content-Type') || '';
            if (type.includes('application/json')) {
                const result = await response.json();
                throw new Error(result.error);
            }
            if (type.includes('text/plain')) {
                throw new Error(await response.text());
            }
            throw new Error(response.status === 403
                ? 'Sessione non valida. Ricarica la pagina.'
                : 'Impossibile completare l’operazione.');
        }
        return response;
    }

    async function json(path, options) {
        return (await request(path, options)).json();
    }

    function cell(value, className = '') {
        const td = document.createElement('td');
        td.className = className;
        td.textContent = value ?? '';
        return td;
    }

    function rowButton(label, className, handler) {
        const button = document.createElement('button');
        button.type = 'button';
        button.className = 'btn btn-sm ' + className;
        button.textContent = label;
        button.addEventListener('click', handler);
        return button;
    }

    function renderEntries() {
        const fragment = document.createDocumentFragment();
        const sortedEntries = [...entries].sort((first, second) => {
            const a = first.values[sortKey];
            const b = second.values[sortKey];
            if (a == null || a === '') return b == null || b === '' ? 0 : 1;
            if (b == null || b === '') return -1;
            const comparison = typeof a === 'number' ? a - b : textCollator.compare(a, b);
            return comparison * sortDirection;
        });
        for (const entry of sortedEntries) {
            const v = entry.values;
            const diameter = diameterFormat.format(v.cylinderDiameterMm);
            const columns = [diameter, v.engineModel, v.displacementCc, v.valveCount, v.engineCode];
            const row = document.createElement('tr');
            row.dataset.search = [...columns, diameter.replace(',', '.')].join(' ').replace(/\s+/g, ' ');
            const detailUrl = base + '/documents?id=' + encodeURIComponent(entry.id);
            row.className = 'engine-index-row';
            row.addEventListener('click', (event) => {
                if (!event.target.closest('a, button, input, select, textarea')) {
                    window.location.href = detailUrl;
                }
            });
            const diameterCell = cell('', 'fw-semibold text-center');
            const detailLink = document.createElement('a');
            detailLink.href = detailUrl;
            detailLink.className = 'engine-index-detail-link';
            detailLink.textContent = diameter;
            detailLink.setAttribute('aria-label', 'Apri documenti del motore con diametro ' + diameter + ' mm');
            diameterCell.append(detailLink);
            const actions = document.createElement('div');
            actions.className = 'd-flex justify-content-end gap-1';
            actions.append(rowButton('Modifica', 'btn-outline-primary', () => editEntry(entry)),
                rowButton('Elimina', 'btn-outline-danger', () => deleteEntry(entry.id, diameter)));
            const actionCell = cell('');
            actionCell.append(actions);
            row.append(diameterCell,
                cell(v.engineModel, 'engine-index-values'),
                cell(v.displacementCc, 'text-center'), cell(v.valveCount, 'text-center'),
                cell(v.engineCode, 'engine-index-values'), actionCell);
            fragment.append(row);
        }
        rows.replaceChildren(fragment);
        liveSearch.apply();
    }

    sortButtons.forEach((button) => {
        button.addEventListener('click', () => {
            if (sortKey === button.dataset.sort) {
                sortDirection *= -1;
            } else {
                sortKey = button.dataset.sort;
                sortDirection = 1;
            }
            sortButtons.forEach((header) => {
                const active = header.dataset.sort === sortKey;
                header.parentElement.setAttribute('aria-sort', active
                    ? (sortDirection === 1 ? 'ascending' : 'descending') : 'none');
                header.querySelector('span').textContent = active ? (sortDirection === 1 ? '▲' : '▼') : '';
            });
            renderEntries();
        });
    });

    async function refreshEntries() {
        rows.setAttribute('aria-busy', 'true');
        show(pageError);
        try {
            entries = await json('/data');
            renderEntries();
        } catch (error) {
            show(pageError, 'Impossibile aggiornare la tabella. ' + error.message);
        } finally {
            rows.setAttribute('aria-busy', 'false');
        }
    }

    function resetEditor() {
        form.reset();
        fields.id.value = '';
        get('engineIndexFormTitle').textContent = 'Inserimento rapido';
        saveButton.textContent = 'Aggiungi motore';
        cancelButton.hidden = true;
        show(formError);
    }

    function editEntry(entry) {
        if (mutationInProgress) return;
        const v = entry.values;
        fields.id.value = entry.id;
        fields.cylinderDiameterMm.value = diameterFormat.format(v.cylinderDiameterMm);
        fields.engineModel.value = v.engineModel ?? '';
        fields.displacementCc.value = v.displacementCc ?? '';
        fields.valveCount.value = v.valveCount ?? '';
        fields.engineCode.value = v.engineCode ?? '';
        get('engineIndexFormTitle').textContent = 'Modifica motore';
        saveButton.textContent = 'Salva modifiche';
        cancelButton.hidden = false;
        show(formError);
        fields.cylinderDiameterMm.focus();
    }

    async function mutate(params, onSuccess, errorElement) {
        if (mutationInProgress) return;
        mutationInProgress = true;
        saveButton.disabled = true;
        cancelButton.disabled = true;
        show(errorElement);
        show(status);
        try {
            await json('/data', {method: 'POST', body: params});
            onSuccess();
            await refreshEntries();
        } catch (error) {
            show(errorElement, error.message);
        } finally {
            saveButton.disabled = false;
            cancelButton.disabled = false;
            mutationInProgress = false;
        }
    }

    async function deleteEntry(id, diameter) {
        if (mutationInProgress || !window.confirm('Eliminare il motore con diametro ' + diameter
                + ' mm, il suo listino e tutti i suoi documenti?')) return;
        const params = new URLSearchParams({action: 'delete', id, csrfToken: csrf});
        await mutate(params, () => {
            if (fields.id.value === id) resetEditor();
            show(status, 'Motore eliminato.');
            fields.cylinderDiameterMm.focus();
        }, pageError);
    }

    form.addEventListener('submit', (event) => {
        event.preventDefault();
        const editing = Boolean(fields.id.value);
        const params = new URLSearchParams(new FormData(form));
        params.set('action', editing ? 'update' : 'create');
        mutate(params, () => {
            resetEditor();
            show(status, editing ? 'Modifiche salvate.' : 'Motore aggiunto.');
            fields.cylinderDiameterMm.focus();
        }, formError);
    });

    cancelButton.addEventListener('click', () => {
        resetEditor();
        fields.cylinderDiameterMm.focus();
    });

    page.querySelectorAll('[data-close-dialog]').forEach((button) => {
        button.addEventListener('click', () => button.closest('dialog').close());
    });

    const printDialog = get('engineIndexPrintDialog');
    const printForm = get('engineIndexPrintForm');
    const printFields = printForm.elements;
    const count = get('engineIndexPrintCount');
    const printError = get('engineIndexPrintError');
    const generateButton = get('engineIndexGeneratePdf');
    const downloadLink = get('engineIndexDownloadPdf');
    const openLink = get('engineIndexOpenPdf');
    const frame = get('engineIndexPdfPreview');
    let countRequest;
    let countTimer;
    let pdfRequest;
    let pdfUrl;

    function clearPdf() {
        pdfRequest?.abort();
        pdfRequest = undefined;
        generateButton.textContent = 'Genera anteprima PDF';
        frame.hidden = true;
        frame.removeAttribute('src');
        for (const link of [downloadLink, openLink]) {
            link.hidden = true;
            link.removeAttribute('href');
        }
        if (pdfUrl) {
            URL.revokeObjectURL(pdfUrl);
            pdfUrl = undefined;
        }
    }

    async function updateCount() {
        const pending = new AbortController();
        countRequest = pending;
        const params = new URLSearchParams(new FormData(printForm));
        try {
            const result = await json('/count?' + params, {signal: pending.signal});
            if (pending.signal.aborted) return;
            count.textContent = result.count === 1 ? '1 motore nell’intervallo' : result.count + ' motori nell’intervallo';
            generateButton.disabled = result.count === 0;
        } catch (error) {
            if (pending.signal.aborted) return;
            count.textContent = '';
            show(printError, error.message);
        }
    }

    function printSelectionChanged() {
        printFields.min.disabled = printFields.all.checked;
        printFields.max.disabled = printFields.all.checked;
        countRequest?.abort();
        window.clearTimeout(countTimer);
        clearPdf();
        show(printError);
        generateButton.disabled = true;
        count.textContent = 'Conteggio in corso…';
        countTimer = window.setTimeout(updateCount, 200);
    }

    get('engineIndexOpenPrint').addEventListener('click', () => {
        printDialog.showModal();
        printSelectionChanged();
    });

    printDialog.addEventListener('close', () => {
        countRequest?.abort();
        window.clearTimeout(countTimer);
        clearPdf();
    });

    printForm.addEventListener('input', printSelectionChanged);
    printForm.addEventListener('submit', async (event) => {
        event.preventDefault();
        if (generateButton.disabled) return;
        clearPdf();
        show(printError);
        generateButton.disabled = true;
        generateButton.textContent = 'Generazione in corso…';
        const pending = new AbortController();
        pdfRequest = pending;
        const params = new URLSearchParams(new FormData(printForm));
        try {
            const response = await request('/pdf?' + params, {signal: pending.signal});
            const pdf = await response.blob();
            if (pending.signal.aborted) return;
            pdfUrl = URL.createObjectURL(pdf);
            frame.src = pdfUrl;
            frame.hidden = false;
            for (const link of [downloadLink, openLink]) {
                link.href = pdfUrl;
                link.hidden = false;
            }
        } catch (error) {
            if (!pending.signal.aborted) show(printError, error.message);
        } finally {
            if (pdfRequest === pending) {
                generateButton.textContent = 'Genera anteprima PDF';
                if (!pending.signal.aborted) generateButton.disabled = false;
            }
        }
    });

    refreshEntries();
})();
