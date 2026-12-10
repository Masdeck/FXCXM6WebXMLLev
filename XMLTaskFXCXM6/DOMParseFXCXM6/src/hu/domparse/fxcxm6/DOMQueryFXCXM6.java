package hu.domparse.fxcxm6;

import java.io.File;
import java.io.IOException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

public class DOMQueryFXCXM6 {

    public static void main(String[] args) throws ParserConfigurationException, IOException, SAXException {

        // beolvasás
        File xmlFile = new File("XMLFXCXM6.xml");

        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder dBuilder = factory.newDocumentBuilder();

        Document doc = dBuilder.parse(xmlFile);

        doc.getDocumentElement().normalize();

        System.out.println("Gyökér elem: " + doc.getDocumentElement().getNodeName() + "\n");

        // 1. hűtőkamrás alapanyagok
        System.out.println("1. A hűtőkamrában tárolt alapanyagok:\n");

        NodeList nodeList = doc.getElementsByTagName("Alapanyag");

        for (int i = 0; i < nodeList.getLength(); i++) {
            Node nNode = nodeList.item(i);

            if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                Element elem = (Element) nNode;

                if ("H".equals(elem.getAttribute("Rkod"))) {
                    String nev = elem.getElementsByTagName("Anev").item(0).getTextContent();
                    String menny = elem.getElementsByTagName("Menny").item(0).getTextContent();
                    String egyseg = elem.getElementsByTagName("MEgyseg").item(0).getTextContent();

                    System.out.println("Alapanyag kód: " + elem.getAttribute("Akod"));
                    System.out.println("Név: " + nev);
                    System.out.println("Mennyiség: " + menny + " " + egyseg + "\n");
                }
            }
        }

        // 2. nyíregyházi beszállítók
        System.out.println("2. A nyíregyházi beszállítók és telefonszámaik:\n");

        nodeList = doc.getElementsByTagName("Beszallito");

        for (int i = 0; i < nodeList.getLength(); i++) {
            Node nNode = nodeList.item(i);

            if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                Element elem = (Element) nNode;

                String varos = elem.getElementsByTagName("Varos").item(0).getTextContent();

                if ("Nyíregyháza".equals(varos)) {
                    String nev = elem.getElementsByTagName("Bnev").item(0).getTextContent();

                    String telefon = "";
                    NodeList telszamok = elem.getElementsByTagName("Telsz");
                    for (int k = 0; k < telszamok.getLength(); k++) {
                        if (k == telszamok.getLength() - 1) {
                            telefon += telszamok.item(k).getTextContent();
                        } else {
                            telefon += telszamok.item(k).getTextContent() + ", ";
                        }
                    }

                    System.out.println("Beszállító kód: " + elem.getAttribute("Bkod"));
                    System.out.println("Név: " + nev);
                    System.out.println("Telefonszám: " + telefon + "\n");
                }
            }
        }

        // 3. késztermékek receptje
        System.out.println("3. A késztermékek és receptjeik:\n");

        NodeList kesztermekek = doc.getElementsByTagName("Kesztermek");

        for (int i = 0; i < kesztermekek.getLength(); i++) {
            Element kt = (Element) kesztermekek.item(i);

            Element recept = (Element) kt.getElementsByTagName("Recept").item(0);

            System.out.println("Késztermék: " + kt.getElementsByTagName("KTnev").item(0).getTextContent());
            System.out.println("Recept kód: " + recept.getAttribute("RCkod"));
            System.out.println("Elkészítési idő: " + recept.getElementsByTagName("ElkeszitesiIdo").item(0).getTextContent() + " perc");
            System.out.println("Nehézség: " + recept.getElementsByTagName("Nehezseg").item(0).getTextContent() + "\n");
        }

        // 4. legnagyobb készletérték (menny * ár)
        System.out.println("4. A legnagyobb készletértékű alapanyag:\n");

        nodeList = doc.getElementsByTagName("Alapanyag");
        double maxErtek = 0;
        String maxNev = "";

        for (int i = 0; i < nodeList.getLength(); i++) {
            Element elem = (Element) nodeList.item(i);

            double menny = Double.parseDouble(elem.getElementsByTagName("Menny").item(0).getTextContent());
            double ar = Double.parseDouble(elem.getElementsByTagName("BeszAr").item(0).getTextContent());
            double ertek = menny * ar;

            if (ertek > maxErtek) {
                maxErtek = ertek;
                maxNev = elem.getElementsByTagName("Anev").item(0).getTextContent();
            }
        }

        System.out.println("Név: " + maxNev);
        System.out.println("Készletérték: " + Math.round(maxErtek) + " Ft\n");

        // 5. 7012 anyagszükséglete 5 adagra
        System.out.println("5. A rántott harcsafilé (7012) alapanyag-szükséglete 5 adagra:\n");

        NodeList felhasznalas = doc.getElementsByTagName("AlapanyagFelkesztermekhez");
        NodeList alapanyagok = doc.getElementsByTagName("Alapanyag");

        for (int i = 0; i < felhasznalas.getLength(); i++) {
            Element f = (Element) felhasznalas.item(i);

            Element szulo = (Element) f.getParentNode();

            if ("7012".equals(szulo.getAttribute("FTkod"))) {
                double menny = Double.parseDouble(f.getElementsByTagName("Menny").item(0).getTextContent());
                String egyseg = f.getElementsByTagName("MEgyseg").item(0).getTextContent();

                // név keresése Akod alapján
                for (int j = 0; j < alapanyagok.getLength(); j++) {
                    Element a = (Element) alapanyagok.item(j);

                    if (f.getAttribute("Akod").equals(a.getAttribute("Akod"))) {
                        String nev = a.getElementsByTagName("Anev").item(0).getTextContent();
                        System.out.println(nev + ": " + Math.round(menny * 5 * 100) / 100.0 + " " + egyseg);
                    }
                }
            }
        }
    }
}
