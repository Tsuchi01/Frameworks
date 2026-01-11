<#include "layout/header.ftl">
<h1 style="margin:0 0 12px; font-size:22px; color:#111827;">Нова книга додана</h1>
<p style="margin:0 0 16px; font-size:14px; color:#374151;">
    Додано нову книгу до каталогу. Нижче деталі:
</p>

<table role="presentation" cellpadding="0" cellspacing="0" width="100%" style="border-collapse:collapse; font-size:14px;">
    <tr>
        <td style="padding:8px 0; color:#6b7280; width:140px;">Назва</td>
        <td style="padding:8px 0; color:#111827; font-weight:600;">${title}</td>
    </tr>
    <tr>
        <td style="padding:8px 0; color:#6b7280;">Автор</td>
        <td style="padding:8px 0; color:#111827;">${author}</td>
    </tr>
    <tr>
        <td style="padding:8px 0; color:#6b7280;">Рік</td>
        <td style="padding:8px 0; color:#111827;">${year}</td>
    </tr>
    <tr>
        <td style="padding:8px 0; color:#6b7280;">Додано</td>
        <td style="padding:8px 0; color:#111827;">${added}</td>
    </tr>
</table>

<#if year < 2000>
    <p style="margin:16px 0 0; padding:10px 12px; background-color:#fef3c7; color:#92400e; border-radius:6px; font-size:13px;">
        Раритетне видання!
    </p>
</#if>
<#include "layout/footer.ftl">
