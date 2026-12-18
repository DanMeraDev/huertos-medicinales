UPDATE calendario_lunar
SET practicas_recomendadas = REPLACE(practicas_recomendadas, 'siembra tubérculos y arros,', 'siembra tubérculos y raíces,')
WHERE practicas_recomendadas LIKE '%siembra tubérculos y arros,%';
