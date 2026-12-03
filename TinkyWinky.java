package teletubs;                          // pasta (pacote) onde o robô fica
import robocode.*;                         // traz as classes do Robocode
import java.awt.Color;                     // traz a classe de cores do Java

// nosso robô, que herda tudo do AdvancedRobot
public class TinkyWinky extends AdvancedRobot
{
	int direcao = 1;                       // 1 = anda para frente, -1 = anda de ré
	double curva = 3;                      // quantos graus ele vira por rodada
	double energiaInimigo = 100;           // energia do inimigo no último scan

	// método principal: roda quando a batalha começa
	public void run() {
		// cores roxas: corpo, canhão e radar
		setColors(new Color(128, 0, 128), new Color(160, 32, 240), new Color(200, 120, 255));
		setBulletColor(new Color(186, 85, 211));   // cor dos tiros

		setAdjustGunForRobotTurn(true);    // canhão gira sem depender do corpo
		setAdjustRadarForGunTurn(true);    // radar gira sem depender do canhão

		while (true) {                     // repete para sempre durante a batalha
			if (pertoDaParede()) {         // se está perto de uma parede
				setMaxVelocity(4);         // anda mais devagar para conseguir virar
				irParaCentro();            // e vira para longe da parede
			} else {                       // se está longe das paredes
				setMaxVelocity(8);         // anda na velocidade máxima
				setTurnRight(curva);       // faz uma curva suave
			}
			setAhead(100 * direcao);       // anda 100 pixels (frente ou ré)
			setTurnRadarRight(360);        // radar gira procurando inimigos
			execute();                     // executa todas as ações ao mesmo tempo
		}
	}

	// devolve true se o robô está perto de alguma parede
	boolean pertoDaParede() {
		double margem = 100;                         // distância considerada "perto"
		return getX() < margem                       // perto da parede esquerda
			|| getY() < margem                       // perto da parede de baixo
			|| getX() > getBattleFieldWidth() - margem    // perto da parede direita
			|| getY() > getBattleFieldHeight() - margem;  // perto da parede de cima
	}

	// vira o robô para longe da parede, em direção ao centro
	void irParaCentro() {
		direcao = 1;                       // perto da parede, sempre anda para frente
		double alvo;                       // direção para onde ele quer ir
		if (getX() < 100) {                // parede da esquerda
			alvo = 90;                     // vai para leste
		} else if (getX() > getBattleFieldWidth() - 100) {   // parede da direita
			alvo = 270;                    // vai para oeste
		} else if (getY() < 100) {         // parede de baixo
			alvo = 0;                      // vai para o norte
		} else {                           // só sobrou a parede de cima
			alvo = 180;                    // vai para o sul
		}

		double giro = alvo - getHeading(); // quanto falta virar
		if (giro > 180) {                  // se passou de 180 graus
			giro = giro - 360;             // é mais curto virar para o outro lado
		}
		if (giro < -180) {                 // se passou de -180 graus
			giro = giro + 360;             // é mais curto virar para o outro lado
		}
		setTurnRight(giro);                // vira o corpo esse tanto
	}

	// roda quando o radar vê um inimigo
	public void onScannedRobot(ScannedRobotEvent e) {
		double queda = energiaInimigo - e.getEnergy();   // quanta energia o inimigo perdeu
		if (queda > 0 && queda <= 3) {     // perdeu entre 0 e 3: provavelmente atirou
			direcao = -direcao;            // inverte o sentido do movimento
			curva = -curva;                // inverte o lado da curva
		}
		energiaInimigo = e.getEnergy();    // guarda a energia atual para o próximo scan

		// quanto o canhão precisa virar para apontar no inimigo
		double giroCanhao = getHeading() + e.getBearing() - getGunHeading();
		if (giroCanhao > 180) {            // se passou de 180 graus
			giroCanhao = giroCanhao - 360; // vira pelo lado mais curto
		}
		if (giroCanhao < -180) {           // se passou de -180 graus
			giroCanhao = giroCanhao + 360; // vira pelo lado mais curto
		}
		setTurnGunRight(giroCanhao);       // vira o canhão

		// atira só se o canhão esfriou e já está quase apontado
		if (getGunHeat() == 0 && giroCanhao < 10 && giroCanhao > -10) {
			if (e.getDistance() < 200) {   // inimigo perto
				setFire(3);                // tiro forte
			} else {                       // inimigo longe
				setFire(1);                // tiro fraco
			}
		}
	}

	// roda quando o robô leva um tiro
	public void onHitByBullet(HitByBulletEvent e) {
		direcao = -direcao;                // inverte o sentido do movimento
	}

	// roda quando o robô bate em outro robô
	public void onHitRobot(HitRobotEvent e) {
		direcao = -direcao;                // inverte o sentido do movimento
	}
}