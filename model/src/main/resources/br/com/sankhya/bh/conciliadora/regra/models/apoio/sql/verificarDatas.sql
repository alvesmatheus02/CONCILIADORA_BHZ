SELECT
   1
FROM BH_TCCESTPVPARC
WHERE
(
	   -- 1 regra: Ja existe intervalo com essas datas
      (:DTINI>= DTINI AND :DTINI <= DTFIN)
      OR
      (:DTFIN >= DTINI AND :DTFIN <= DTFIN)
      OR
      -- 2 regra: Ultrapassa um intervalo ja existente
	  (:DTINI <= DTINI AND :DTFIN >= DTFIN)
)
AND PONTOVENDA = :PONTOVENDA
AND ESTABELECIMENTO = :ESTABELECIMENTO
AND CODPARCADMIN = :CODPARCADMIN
AND CODEMP = :CODEMP
