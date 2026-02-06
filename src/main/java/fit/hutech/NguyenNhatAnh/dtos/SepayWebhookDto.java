package fit.hutech.NguyenNhatAnh.dtos;

import lombok.Data;

@Data
public class SepayWebhookDto {
    private Long id; // ID giao dá»‹ch táº¡i SePay
    private String gateway; // NgÃ¢n hÃ ng (MBBank, VCB...)
    private String transactionDate; // Thá»i gian giao dá»‹ch
    private String accountNumber; // Sá»‘ tÃ i khoáº£n ngÆ°á»i nháº­n
    private String subAccount; 
    private String code; 
    private String content; // Ná»™i dung chuyá»ƒn khoáº£n (Quan trá»ng: chá»©a mÃ£ Ä‘Æ¡n hÃ ng)
    private String transferType; // in (tiá»n vÃ o) hoáº·c out (tiá»n ra)
    private Double transferAmount; // Sá»‘ tiá»n giao dá»‹ch
    private Double accumulated; // Sá»‘ dÆ° lÅ©y káº¿
    private String referenceCode; // MÃ£ tham chiáº¿u ngÃ¢n hÃ ng
    private String description; // MÃ´ táº£ Ä‘áº§y Ä‘á»§
}

