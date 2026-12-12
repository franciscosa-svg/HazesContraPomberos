package br.com.programandofodacci.hazescontrapomberos.models.enums;
public enum Estados {
    FALTA("", 0),
    SUCESSO("", 0),
    ERRO("", 0 );

    private String msg;
    private int valor;
    private Estados(String msg, int valor) {
    }

    //Getter
    public String getMsg() {    
        return msg;
    }
    public int getValor() {
        return valor;
    }
    

    //Setter
    public Estados setMsg(String msg) {
        this.msg = msg;
        return this;
    }
    public Estados setValor(int valor) {
        this.valor = valor;
        return this;
    }
    
    
    
    
}
