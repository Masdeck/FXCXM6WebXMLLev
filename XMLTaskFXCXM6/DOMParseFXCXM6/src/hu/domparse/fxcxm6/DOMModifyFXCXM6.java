package hu.domparse.fxcxm6;

import java.io.File;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

public class DOMModifyFXCXM6 {

    public static void main(String[] args) {

        try {
            // beolvasás
            File xmlFile = new File("XMLFXCXM6.xml");

            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder dBuilder = factory.newDocumentBuilder();

            Document doc = dBuilder.parse(xmlFile);

            doc.getDocumentElement().normalize();

            // 1. harcsafilé ára
            NodeList nList = doc.getElementsByTagName("Alapanyag");

            for (int i = 0; i < nList.getLength(); i++) {
                Node alapanyag = nList.item(i);
                Element aElem = (Element) alapanyag;

                if ("4056".equals(aElem.getAttribute("Akod"))) {
                    NodeList list = alapanyag.getChildNodes();

                    for (int temp = 0; temp < list.getLength(); temp++) {
                        Node node = list.item(temp);
                        if (node.getNodeType() == Node.ELEMENT_NODE) {
                            Element eElement = (Element) node;
                            if ("BeszAr".equals(eElement.getNodeName())) {
                                eElement.setTextContent("3729");
                            }
                        }
                    }
                }
            }

            // 2. RC03 nehézsége
            nList = doc.getElementsByTagName("Recept");

            for (int i = 0; i < nList.getLength(); i++) {
                Element recept = (Element) nList.item(i);

                if ("RC03".equals(recept.getAttribute("RCkod"))) {
                    recept.getElementsByTagName("Nehezseg").item(0).setTextContent("közepes");
                }
            }

            // 3. 7013 raktárhelye H -> K (attribútum)
            Node felkesz = doc.getElementsByTagName("Felkesztermek").item(1);

            NamedNodeMap attr = felkesz.getAttributes();
            Node nodeAttr = attr.getNamedItem("Rkod");
            nodeAttr.setTextContent("K");

            // 4. 7012 készlete -2
            nList = doc.getElementsByTagName("Felkesztermek");

            for (int i = 0; i < nList.getLength(); i++) {
                Element ft = (Element) nList.item(i);

                if ("7012".equals(ft.getAttribute("FTkod"))) {
                    Node mennyNode = ft.getElementsByTagName("Menny").item(0);
                    int menny = Integer.parseInt(mennyNode.getTextContent());
                    mennyNode.setTextContent(String.valueOf(menny - 2));
                }
            }

            // 5. 1029 alapanyagainak törlése
            nList = doc.getElementsByTagName("Kesztermek");

            for (int i = 0; i < nList.getLength(); i++) {
                Element kt = (Element) nList.item(i);

                if ("1029".equals(kt.getAttribute("KTkod"))) {
                    NodeList childNodes = kt.getChildNodes();

                    // visszafelé, különben kimarad elem
                    for (int count = childNodes.getLength() - 1; count >= 0; count--) {
                        Node node = childNodes.item(count);

                        if ("AlapanyagKesztermekhez".equals(node.getNodeName())) {
                            kt.removeChild(node);
                        }
                    }
                }
            }

            // kiírás konzolra és fájlba
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            DOMSource source = new DOMSource(doc);

            System.out.println("-------------Módosított XML fájl-------------");
            StreamResult consoleResult = new StreamResult(System.out);
            transformer.transform(source, consoleResult);

            StreamResult fileResult = new StreamResult(new File("XMLFXCXM6_mod.xml"));
            transformer.transform(source, fileResult);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
