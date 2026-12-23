# -*- coding: utf-8 -*-
"""共享排版工具：课程智慧教学平台 Word 文档生成"""
from docx.shared import Pt, Cm, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT, WD_ALIGN_VERTICAL
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

SONG = '宋体'
HEI = '黑体'
BLACK = RGBColor(0, 0, 0)


def set_fonts(run, east=SONG, ascii_f=None, size=12, bold=False, color=None):
    run.font.name = ascii_f or east
    run.font.size = Pt(size)
    run.font.bold = bold
    if color is not None:
        run.font.color.rgb = color
    rPr = run._element.get_or_add_rPr()
    rFonts = rPr.find(qn('w:rFonts'))
    if rFonts is None:
        rFonts = OxmlElement('w:rFonts')
        rPr.insert(0, rFonts)
    rFonts.set(qn('w:eastAsia'), east)
    rFonts.set(qn('w:ascii'), ascii_f or east)
    rFonts.set(qn('w:hAnsi'), ascii_f or east)


def setup_doc(doc):
    sec = doc.sections[0]
    sec.page_width, sec.page_height = Cm(21), Cm(29.7)
    sec.top_margin = sec.bottom_margin = Cm(2.5)
    sec.left_margin = sec.right_margin = Cm(2.6)
    normal = doc.styles['Normal']
    normal.font.name = SONG
    normal.font.size = Pt(12)
    normal.element.get_or_add_rPr().get_or_add_rFonts().set(qn('w:eastAsia'), SONG)
    for name, size in (('Heading 1', 16), ('Heading 2', 14), ('Heading 3', 12)):
        hs = doc.styles[name]
        hs.font.name = HEI
        hs.font.size = Pt(size)
        hs.font.bold = True
        hs.font.color.rgb = BLACK
        hs.element.get_or_add_rPr().get_or_add_rFonts().set(qn('w:eastAsia'), HEI)
    _add_page_number(sec)


def _add_page_number(sec):
    par = sec.footer.paragraphs[0]
    par.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r1 = par.add_run('第 ')
    set_fonts(r1, size=9)
    run = par.add_run()
    fld1 = OxmlElement('w:fldChar')
    fld1.set(qn('w:fldCharType'), 'begin')
    instr = OxmlElement('w:instrText')
    instr.set(qn('xml:space'), 'preserve')
    instr.text = 'PAGE'
    fld2 = OxmlElement('w:fldChar')
    fld2.set(qn('w:fldCharType'), 'end')
    run._r.append(fld1)
    run._r.append(instr)
    run._r.append(fld2)
    set_fonts(run, size=9)
    r2 = par.add_run(' 页')
    set_fonts(r2, size=9)


def p(doc, text='', size=12, bold=False, east=SONG, align=None, first_indent=False,
      space_before=0, space_after=0, line=1.5):
    par = doc.add_paragraph()
    pf = par.paragraph_format
    pf.line_spacing = line
    pf.space_before = Pt(space_before)
    pf.space_after = Pt(space_after)
    if align is not None:
        par.alignment = align
    if first_indent:
        pf.first_line_indent = Pt(size * 2)
    lines = text.split('\n')
    for i, ln in enumerate(lines):
        run = par.add_run()
        if i > 0:
            run.add_break()
        run.add_text(ln)
        set_fonts(run, east=east, size=size, bold=bold)
    return par


def h(doc, text, level=1):
    par = doc.add_paragraph(style='Heading %d' % level)
    pf = par.paragraph_format
    pf.line_spacing = 1.5
    pf.space_before = Pt({1: 14, 2: 10, 3: 6}[level])
    pf.space_after = Pt({1: 8, 2: 6, 3: 4}[level])
    pf.keep_with_next = True
    run = par.add_run(text)
    set_fonts(run, east=HEI, size={1: 16, 2: 14, 3: 12}[level], bold=True, color=BLACK)
    return par


def code(doc, text, size=10.5):
    for line in text.split('\n'):
        par = doc.add_paragraph()
        pf = par.paragraph_format
        pf.line_spacing = 1.2
        pf.space_before = Pt(2)
        pf.space_after = Pt(2)
        pf.left_indent = Cm(0.8)
        run = par.add_run(line)
        set_fonts(run, east=SONG, ascii_f='Consolas', size=size)
        pPr = par._p.get_or_add_pPr()
        shd = OxmlElement('w:shd')
        shd.set(qn('w:val'), 'clear')
        shd.set(qn('w:color'), 'auto')
        shd.set(qn('w:fill'), 'F2F2F2')
        pPr.append(shd)


def table(doc, headers, rows, widths=None, size=10.5, center_cols=()):
    t = doc.add_table(rows=1, cols=len(headers))
    t.style = 'Table Grid'
    t.alignment = WD_TABLE_ALIGNMENT.CENTER
    t.autofit = False
    tblPr = t._tbl.tblPr
    layout = OxmlElement('w:tblLayout')
    layout.set(qn('w:type'), 'fixed')
    tblPr.append(layout)
    trPr = t.rows[0]._tr.get_or_add_trPr()
    th = OxmlElement('w:tblHeader')
    th.set(qn('w:val'), 'true')
    trPr.append(th)
    for i, htxt in enumerate(headers):
        _fill_cell(t.rows[0].cells[i], htxt, size=size, bold=True, east=HEI, center=True, fill='D9D9D9')
    for row in rows:
        cells = t.add_row().cells
        for i, val in enumerate(row):
            _fill_cell(cells[i], val, size=size, bold=False, east=SONG, center=(i in center_cols))
    if widths:
        for i, w in enumerate(widths):
            for row in t.rows:
                row.cells[i].width = Cm(w)
    return t


def _fill_cell(cell, text, size, bold, east, center, fill=None):
    cell.vertical_alignment = WD_ALIGN_VERTICAL.CENTER
    par = cell.paragraphs[0]
    pf = par.paragraph_format
    pf.line_spacing = 1.15
    pf.space_before = Pt(2)
    pf.space_after = Pt(2)
    if center:
        par.alignment = WD_ALIGN_PARAGRAPH.CENTER
    if fill:
        tcPr = cell._tc.get_or_add_tcPr()
        shd = OxmlElement('w:shd')
        shd.set(qn('w:val'), 'clear')
        shd.set(qn('w:color'), 'auto')
        shd.set(qn('w:fill'), fill)
        tcPr.append(shd)
    lines = str(text).split('\n')
    for i, ln in enumerate(lines):
        run = par.add_run()
        if i > 0:
            run.add_break()
        run.add_text(ln)
        set_fonts(run, east=east, size=size, bold=bold)


def cover(doc, doc_name, version='V1.0'):
    for _ in range(4):
        p(doc, '', space_after=0)
    p(doc, '课程智慧教学平台', size=26, bold=True, east=HEI,
      align=WD_ALIGN_PARAGRAPH.CENTER, space_after=16)
    p(doc, doc_name, size=22, bold=True, east=HEI,
      align=WD_ALIGN_PARAGRAPH.CENTER, space_after=70)
    for label, val in (('项目名称', '课程智慧教学平台（2026专业实践课程设计）'),
                       ('文档名称', doc_name),
                       ('课程名称', '计算机专业实践'),
                       ('文档版本', version),
                       ('编制日期', '2026年12月')):
        p(doc, '%s：%s' % (label, val), size=14, align=WD_ALIGN_PARAGRAPH.CENTER,
          space_after=12)
    doc.add_page_break()
