package br.com.programandofodacci.hazescontrapomberos.models;
import br.com.programandofodacci.hazescontrapomberos.models.enums.Estados;
import br.com.programandofodacci.hazescontrapomberos.models.enums.TipoPlanta;
public class Planta {
    protected String nome;
    protected int vida;
    protected int custo;
    protected String img;
    protected int defesa;
    protected int dano;
    protected int level = 0;
    protected int custoLevel;
    protected int levelMAX = 10;
    protected TipoPlanta tipo = TipoPlanta.UTILIDADE;
    protected int cooldownPlantioSegundos;

    protected boolean ativa = true;
    //Construtor
    public Planta() {
    }
    public Planta(String nome, int vida, int custo, String img, int defesa, int dano) {
        this(nome, vida, custo, img, defesa, dano, TipoPlanta.UTILIDADE, 0);
    }

    public Planta(String nome, int vida, int custo, String img, int defesa, int dano,
            TipoPlanta tipo, int cooldownPlantioSegundos) {
        this.nome = nome;
        this.vida = vida;
        this.custo = custo;
        this.img = img;
        this.defesa = defesa;
        this.dano = dano;
        this.tipo = tipo;
        this.cooldownPlantioSegundos = cooldownPlantioSegundos;
        
        this.custoLevel = custo / 4 + 25;
        
    }
    
    
    
    //Getters
    public String getNome() {
        return nome;
    }
    public int getVida() {
        return vida;
    }
    public int getCusto() {
        return custo;
    }
    public String getImg() {
        return img;
    }
    public int getDefesa() {
        return defesa;
    }
    public int getDano() {
        return dano;
    }
    public boolean isAtiva() {
        return ativa;
    }
    public int getLevel() {
        return level;
    }
    public int getCustoLevel() {
        return custoLevel;
    }
    public int getLevelMAX() {
        return levelMAX;
    }
    public TipoPlanta getTipo() {
        return tipo;
    }
    public int getCooldownPlantioSegundos() {
        return cooldownPlantioSegundos;
    }

    public Planta novaInstancia() {
        Planta copia = new Planta(nome, vida, custo, img, defesa, dano, tipo, cooldownPlantioSegundos);
        copia.level = level;
        copia.custoLevel = custoLevel;
        copia.levelMAX = levelMAX;
        copia.ativa = ativa;
        return copia;
    }
    
    
    
    
    
    //Setters
    public void setNome(String nome) {
        this.nome = nome;
        alterarPlanta();
    }
    public void setVida(int vida) {
        this.vida = vida;
        alterarPlanta();
    }
    public void setCusto(int custo) {
        this.custo = custo;
    }
    public void setImg(String img) {
        this.img = img;
        alterarPlanta();
    }
    public void setDefesa(int defesa) {
        this.defesa = defesa;
    }
    public void setDano(int dano) {
        this.dano = dano;
    }
    public void setLevel(int level) {
        this.level = level;
    }
    public void setCustoLevel(int custoLevel) {
        this.custoLevel = custoLevel;
    }
    public void setLevelMAX(int levelMAX) {
        this.levelMAX = levelMAX;
    }
    
    
    
    //Extra
    public void alterarPlanta(){
        this.ativa = vida > 0;
    }
    
    public Estados atualizarLevel(int quantidadeSementes){
        if(levelMAX > level && quantidadeSementes >= custoLevel) {
            level++;
            custoLevel += (custo / 4) + 25;
            return Estados.SUCESSO.setMsg("Planta " + nome + "upada").setValor(custoLevel);
        }
        else if(levelMAX == level){
            return Estados.ERRO.setMsg("Erro, planta no level maximo");
        }
        else if(quantidadeSementes < custoLevel){
            return Estados.FALTA.setMsg("Falta de sementes").setValor(quantidadeSementes - custoLevel);
        }
        else{
            return Estados.ERRO;
        }
    }
    
    public Estados atualizarLevelInfinito(int quantidadeSementes, int levelMax){
        if(levelMAX > level && quantidadeSementes >= custoLevel) {
            level++;
            custoLevel += ((custo / 4) + 25) * (level / 10);
            return Estados.SUCESSO.setMsg("Planta " + nome + "upada").setValor(custoLevel);
        }
        else if(levelMAX == level){
            return Estados.ERRO.setMsg("Erro, planta no level maximo");
        }
        else if(quantidadeSementes < custoLevel){
            return Estados.FALTA.setMsg("Falta de sementes").setValor(quantidadeSementes - custoLevel);
        }
        else{
            return Estados.ERRO;
        }
    }
    
    
}
