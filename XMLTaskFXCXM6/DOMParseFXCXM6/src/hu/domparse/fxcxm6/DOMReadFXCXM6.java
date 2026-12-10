package hu.domparse.fxcxm6;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

public class DOMReadFXCXM6 {

    // ide gyűlik a fájlba mentendő szöveg
    static StringBuilder kimenet = new StringBuilder();

    public static void main(String[] args) {

        try {
            // beolvasás
            File xmlFile = new File("XMLFXCXM6.xml");

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = factory.newDocumentBuilder();

            Document doc = dBuilder.parse(xmlFile);

            doc.getDocumentElement().normalize();

            kiir("Gyökér elem: " + doc.getDocumentElement().getNodeName() + "\n");

            // raktárhelyek
            NodeList nList = doc.getElementsByTagName("Raktarhely");
            for (int i = 0; i < nList.getLength(); i++) {
                Node nNode = nList.item(i);
                kiir("Aktuális elem: " + nNode.getNodeName());

                if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                    Element elem = (Element) nNode;
                    kiir("Raktár kód: " + elem.getAttribute("Rkod"));
                    kiir("Név: " + elem.getElementsByTagName("Rnev").item(0).getTextContent());
                    kiir("Hőmérséklet: " + elem.getElementsByTagName("Homerseklet").item(0).getTextContent() + " °C");
                    kiir("Kapacitás: " + elem.getElementsByTagName("Kapacitas").item(0).getTextContent() + "\n");
                }
            }

            // beszállítók
            nList = doc.getElementsByTagName("Beszallito");
            for (int i = 0; i < nList.getLength(); i++) {
                Node nNode = nList.item(i);
                kiir("Aktuális elem: " + nNode.getNodeName());

                if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                    Element elem = (Element) nNode;
                    kiir("Beszállító kód: " + elem.getAttribute("Bkod"));
                    kiir("Név: " + elem.getElementsByTagName("Bnev").item(0).getTextContent());

                    // több telefonszám is lehet
                    NodeList telszamok = elem.getElementsByTagName("Telsz");
                    for (int j = 0; j < telszamok.getLength(); j++) {
                        kiir("Telefonszám: " + telszamok.item(j).getTextContent());
                    }

                    String irsz = elem.getElementsByTagName("IrSz").item(0).getTextContent();
                    String varos = elem.getElementsByTagName("Varos").item(0).getTextContent();
                    String uhsz = elem.getElementsByTagName("UHsz").item(0).getTextContent();
                    kiir("Cím: " + irsz + " " + varos + ", " + uhsz + "\n");
                }
            }

            // alapanyagok
            nList = doc.getElementsByTagName("Alapanyag");
            for (int i = 0; i < nList.getLength(); i++) {
                Node nNode = nList.item(i);
                kiir("Aktuális elem: " + nNode.getNodeName());

                if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                    Element elem = (Element) nNode;
                    kiir("Alapanyag kód: " + elem.getAttribute("Akod"));
                    kiir("Raktár kód: " + elem.getAttribute("Rkod"));
                    kiir("Beszállító kód: " + elem.getAttribute("Bkod"));
                    kiir("Név: " + elem.getElementsByTagName("Anev").item(0).getTextContent());
                    kiir("Mennyiség: " + elem.getElementsByTagName("Menny").item(0).getTextContent()
                            + " " + elem.getElementsByTagName("MEgyseg").item(0).getTextContent());
                    kiir("Beszerzési ár: " + elem.getElementsByTagName("BeszAr").item(0).getTextContent() + " Ft\n");
                }
            }

            // félkésztermékek
            nList = doc.getElementsByTagName("Felkesztermek");
            for (int i = 0; i < nList.getLength(); i++) {
                Node nNode = nList.item(i);
                kiir("Aktuális elem: " + nNode.getNodeName());

                if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                    Element elem = (Element) nNode;
                    kiir("Félkésztermék kód: " + elem.getAttribute("FTkod"));
                    kiir("Raktár kód: " + elem.getAttribute("Rkod"));
                    kiir("Név: " + elem.getElementsByTagName("FTnev").item(0).getTextContent());
                    kiir("Mennyiség: " + elem.getElementsByTagName("Menny").item(0).getTextContent());
                    kiir("Lejárati idő: " + elem.getElementsByTagName("LejaratiIdo").item(0).getTextContent() + "\n");
                }
            }

            // késztermékek
            nList = doc.getElementsByTagName("Kesztermek");
            for (int i = 0; i < nList.getLength(); i++) {
                Node nNode = nList.item(i);
                kiir("Aktuális elem: " + nNode.getNodeName());

                if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                    Element elem = (Element) nNode;
                    kiir("Késztermék kód: " + elem.getAttribute("KTkod"));
                    kiir("Név: " + elem.getElementsByTagName("KTnev").item(0).getTextContent());
                    kiir("Mennyiség: " + elem.getElementsByTagName("Menny").item(0).getTextContent());
                    kiir("Eladási ár: " + elem.getElementsByTagName("EladasiAr").item(0).getTextContent() + " Ft\n");
                }
            }

            // receptek
            nList = doc.getElementsByTagName("Recept");
            for (int i = 0; i < nList.getLength(); i++) {
                Node nNode = nList.item(i);
                kiir("Aktuális elem: " + nNode.getNodeName());

                if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                    Element elem = (Element) nNode;
                    kiir("Recept kód: " + elem.getAttribute("RCkod"));
                    // a KTkod a szülő elemen van
                    Element szulo = (Element) elem.getParentNode();
                    kiir("Késztermék kód: " + szulo.getAttribute("KTkod"));
                    kiir("Elkészítési idő: " + elem.getElementsByTagName("ElkeszitesiIdo").item(0).getTextContent() + " perc");
                    kiir("Adag: " + elem.getElementsByTagName("Adag").item(0).getTextContent());
                    kiir("Nehézség: " + elem.getElementsByTagName("Nehezseg").item(0).getTextContent() + "\n");
                }
            }

            // kapcsoló elemek (M:N)
            String[] kapcsolatok = {"AlapanyagFelkesztermekhez", "FelkesztermekKesztermekhez", "AlapanyagKesztermekhez"};
            for (int k = 0; k < kapcsolatok.length; k++) {
                nList = doc.getElementsByTagName(kapcsolatok[k]);
                for (int i = 0; i < nList.getLength(); i++) {
                    Node nNode = nList.item(i);
                    kiir("Aktuális elem: " + nNode.getNodeName());

                    if (nNode.getNodeType() == Node.ELEMENT_NODE) {
                        Element elem = (Element) nNode;

                        Element szulo = (Element) elem.getParentNode();
                        if (szulo.hasAttribute("KTkod")) {
                            kiir("Késztermék kód: " + szulo.getAttribute("KTkod"));
                        } else {
                            kiir("Félkésztermék (szülő) kód: " + szulo.getAttribute("FTkod"));
                        }
                        if (elem.hasAttribute("FTkod")) {
                            kiir("Félkésztermék kód: " + elem.getAttribute("FTkod"));
                        }
                        if (elem.hasAttribute("Akod")) {
                            kiir("Alapanyag kód: " + elem.getAttribute("Akod"));
                        }
                        kiir("Mennyiség: " + elem.getElementsByTagName("Menny").item(0).getTextContent()
                                + " " + elem.getElementsByTagName("MEgyseg").item(0).getTextContent() + "\n");
                    }
                }
            }

            // mentés fájlba
            FileWriter writer = new FileWriter("XMLFXCXM6_read.txt");
            writer.write(kimenet.toString());
            writer.close();
            System.out.println("A kiírás mentve: XMLFXCXM6_read.txt");

        } catch (ParserConfigurationException e) {
            e.printStackTrace();
        } catch (SAXException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // konzolra ír és eltárol
    static void kiir(String sor) {
        System.out.println(sor);
        kimenet.append(sor).append("\n");
    }
}
