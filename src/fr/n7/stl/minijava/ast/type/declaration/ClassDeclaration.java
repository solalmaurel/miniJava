/**
 * 
 */
package fr.n7.stl.minijava.ast.type.declaration;

import java.util.List;

import fr.n7.stl.minic.ast.SemanticsUndefinedException;
import fr.n7.stl.minic.ast.instruction.Instruction;
import fr.n7.stl.minic.ast.instruction.declaration.FunctionDeclaration;
import fr.n7.stl.minic.ast.scope.Declaration;
import fr.n7.stl.minic.ast.scope.HierarchicalScope;
import fr.n7.stl.minic.ast.scope.SymbolTable;
import fr.n7.stl.minic.ast.type.Type;
import fr.n7.stl.minijava.ast.type.ClassType;
import fr.n7.stl.tam.ast.Fragment;
import fr.n7.stl.tam.ast.Register;
import fr.n7.stl.tam.ast.TAMFactory;

/**
 * 
 */
public class ClassDeclaration implements Instruction, Declaration {
	
	protected List<ClassElement> elements;
	
	protected boolean concrete;
	
	protected String name;
	
	protected String ancestor;

	protected HierarchicalScope<Declaration> scope;

	/**
	 * 
	 */
	public ClassDeclaration(boolean _concrete, String _name, String _ancestor, List<ClassElement> _elements) {
		this.concrete = _concrete;
		this.name = _name;
		this.ancestor = _ancestor;
		this.elements = _elements;
		this.scope = null;
		
		// Définir le nom de classe pour toutes les méthodes
		for (ClassElement element : this.elements) {
			if (element instanceof MethodDeclaration) {
				((MethodDeclaration) element).setClassName(this.name);
			}
		}
	}
	
	/**
	 * 
	 */
	public ClassDeclaration(boolean _concrete, String _name, List<ClassElement> _elements) {
		this( _concrete, _name, null, _elements);
	}

	public AttributeDeclaration getAttribute(String name){
		for (ClassElement element : this.elements) {
			if (element instanceof AttributeDeclaration) {
				AttributeDeclaration attribute = (AttributeDeclaration) element;
				if (attribute.getName().equals(name)) {
					return attribute;
				}
			}
		}
		return null;
	}
	
	public MethodDeclaration getMethod(String name){
		// Chercher d'abord dans la classe courante
		for (ClassElement element : this.elements) {
			if (element instanceof MethodDeclaration) {
				MethodDeclaration method = (MethodDeclaration) element;
				if (method.getName().equals(name)) {
					return method;
				}
			}
		}
		
		// Si pas trouvé et qu'il y a un ancêtre, chercher dans la hiérarchie
		if (this.ancestor != null && this.scope != null) {
			Declaration ancestorDecl = this.scope.get(this.ancestor);
			if (ancestorDecl instanceof ClassDeclaration) {
				ClassDeclaration ancestorClass = (ClassDeclaration) ancestorDecl;
				return ancestorClass.getMethod(name);
			}
		}
		
		return null;
	}

	@Override
	public boolean collectAndPartialResolve(HierarchicalScope<Declaration> _scope) {
		if (!_scope.accepts(this)) {
			return false;
		}
		_scope.register(this);
		this.scope = _scope;

		HierarchicalScope<Declaration> newScope = new SymbolTable(_scope);
		
		boolean result = true;

		if (this.ancestor != null) {
			Declaration ancestorDeclaration = _scope.get(this.ancestor);
			if (ancestorDeclaration == null || !(ancestorDeclaration instanceof ClassDeclaration)) {
				return false;
			}
		}

		for (ClassElement element : this.elements) {
			result = result && _scope.accepts(element);
			if (!newScope.accepts(element)) {
				return false;
			}
			newScope.register(element);
			return true;
		}
		return result;
	}

	@Override
	public boolean collectAndPartialResolve(HierarchicalScope<Declaration> _scope, FunctionDeclaration _container) {
		return this.collectAndPartialResolve(_scope);
	}

	@Override
	public boolean completeResolve(HierarchicalScope<Declaration> _scope) {
		boolean result = true;

		if (this.ancestor != null) {
			Declaration ancestorDeclaration = _scope.get(this.ancestor);
			if (!(ancestorDeclaration instanceof ClassDeclaration parentClass)) {
				System.err.println("Erreur : classe parente inconnue pour " + this.name);
				result = false;
			} else {
				result = result && parentClass.completeResolve(_scope);

				for (ClassElement inherited : parentClass.elements) {
					boolean alreadyExists = this.elements.stream()
							.anyMatch(e -> e.getName().equals(inherited.getName()));
					if (!alreadyExists) {
						this.elements.add(0, inherited);
					}
				}
			}
		}

		for (ClassElement element : this.elements) {
			if (element instanceof Declaration) {
				Declaration decl = (Declaration) element;
				result = result && decl.getType().completeResolve(_scope);
			}
		}

		return result;
	}


	@Override
	public boolean checkType() {
		boolean result = true;
		for (ClassElement element : this.elements) {
			if (element instanceof Declaration) {
				result = result && ((Declaration)element).getType() != null;
			}
		}
		return result;
	}

	@Override
	public int allocateMemory(Register _register, int _offset) {
		int offset = _offset;
		for (ClassElement element : this.elements) {
			if (element instanceof Instruction) {
				offset += ((Instruction)element).allocateMemory(_register, offset);
			}
		}
		return offset - _offset;
	}

	@Override
	public Fragment getCode(TAMFactory _factory) {
		Fragment fragment = _factory.createFragment();
		for (ClassElement element : this.elements) {
			if (element instanceof Instruction) {
				fragment.append(((Instruction)element).getCode(_factory));
			}
		}
		return fragment;
	}

	@Override
	public String getName() {
		return this.name;
	}

	public String getAncestor() {
		return this.ancestor;
	}

	public List<ClassElement> getElements() {
		return this.elements;
	}

	@Override
	public Type getType() {
		return new ClassType(this.name);
	}
	
	@Override
	public String toString() {
		String image = "";
		if (! this.concrete) {
			image += "abstract ";
		}
		image += "class " + this.name + " ";
		if (this.ancestor != null) {
			image += "extends " + this.ancestor + " ";
		}
		image += "{\n";
		for (ClassElement e : this.elements) {
			image += e;
		}
		image += "}\n";
		return image;
	}

}
